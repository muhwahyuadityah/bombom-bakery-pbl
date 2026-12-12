<?php

namespace App\Services;

use Beste\Clock\SystemClock;
use GuzzleHttp\Client;
use Illuminate\Support\Facades\Cache;
use Kreait\Firebase\Contract\Auth;
use Kreait\Firebase\Exception\Auth\UserNotFound;
use Kreait\Firebase\Factory;
use Kreait\Firebase\Http\HttpClientOptions;
use Kreait\Firebase\JWT\Action\FetchGooglePublicKeys\WithGuzzle;
use Kreait\Firebase\JWT\Action\FetchGooglePublicKeys\WithPsr6Cache;
use Kreait\Firebase\JWT\Action\VerifyIdToken\WithLcobucciJWT;
use Kreait\Firebase\JWT\GooglePublicKeys;
use Kreait\Firebase\JWT\IdTokenVerifier;
use RuntimeException;
use Symfony\Component\Cache\Adapter\Psr16Adapter;

class FirebaseAuthService
{
    public function isConfigured(): bool
    {
        if (app()->runningUnitTests()) {
            return false;
        }

        $credentials = config('firebase.projects.app.credentials');

        if (is_array($credentials)) {
            return ! empty($credentials['project_id']);
        }

        if (! is_string($credentials) || trim($credentials) === '') {
            return false;
        }

        return is_file($this->resolveCredentialsPath($credentials));
    }

    /**
     * @return array{uid: string, email: string, name: ?string, email_verified: bool}
     */
    public function verifyIdToken(string $idToken): array
    {
        $caPath = $this->fallbackCaBundlePath();
        if ($caPath !== null) {
            return $this->verifyWithFallbackCa($idToken, $caPath);
        }

        $verified = $this->auth()->verifyIdToken($idToken, checkIfRevoked: true, leewayInSeconds: 60);
        $claims = $verified->claims();

        $uid = (string) $claims->get('sub', '');
        $email = strtolower((string) $claims->get('email', ''));

        if ($uid === '' || $email === '') {
            throw new RuntimeException('Token Firebase tidak memiliki identitas UID atau email.');
        }

        return [
            'uid' => $uid,
            'email' => $email,
            'name' => $claims->has('name') ? (string) $claims->get('name') : null,
            'email_verified' => (bool) $claims->get('email_verified', false),
        ];
    }

    public function provisionUser(string $email, string $password, string $name, bool $disabled = false): ?string
    {
        if (! $this->isConfigured()) {
            return null;
        }

        $auth = $this->auth();
        $normalizedEmail = strtolower(trim($email));

        try {
            $existing = $auth->getUserByEmail($normalizedEmail);
            $updated = $auth->updateUser($existing->uid, [
                'displayName' => $name,
                'password' => $password,
                'disabled' => $disabled,
                'emailVerified' => true,
            ]);

            return $updated->uid;
        } catch (UserNotFound) {
            $created = $auth->createUser([
                'email' => $normalizedEmail,
                'emailVerified' => true,
                'password' => $password,
                'displayName' => $name,
                'disabled' => $disabled,
            ]);

            return $created->uid;
        }
    }

    /**
     * @param  array{name?: string, password?: string, is_active?: bool}  $changes
     */
    public function syncUser(string $email, ?string $uid, array $changes): ?string
    {
        if (! $this->isConfigured()) {
            return $uid;
        }

        $auth = $this->auth();
        $resolvedUid = $uid;

        if (! $resolvedUid) {
            try {
                $resolvedUid = $auth->getUserByEmail(strtolower(trim($email)))->uid;
            } catch (UserNotFound) {
                return null;
            }
        }

        $payload = [];
        if (array_key_exists('name', $changes)) {
            $payload['displayName'] = $changes['name'];
        }
        if (array_key_exists('password', $changes) && $changes['password'] !== '') {
            $payload['password'] = $changes['password'];
        }
        if (array_key_exists('is_active', $changes)) {
            $payload['disabled'] = ! (bool) $changes['is_active'];
        }

        if ($payload !== []) {
            $auth->updateUser($resolvedUid, $payload);
        }

        if (array_key_exists('is_active', $changes) && $changes['is_active'] === false) {
            $auth->revokeRefreshTokens($resolvedUid);
        }

        return $resolvedUid;
    }

    /**
     * @return array{uid: string, email: string, name: ?string, email_verified: bool}
     */
    private function verifyWithFallbackCa(string $idToken, string $caPath): array
    {
        $credentialsPath = $this->resolveCredentialsPath((string) config('firebase.projects.app.credentials'));
        $json = json_decode((string) file_get_contents($credentialsPath), true);
        $projectId = (string) ($json['project_id'] ?? '');
        if ($projectId === '') {
            throw new RuntimeException('project_id Firebase tidak ditemukan pada kredensial.');
        }

        $clock = SystemClock::create();
        $cache = new Psr16Adapter(Cache::store((string) config('firebase.projects.app.cache_store', 'file')));
        $innerKeys = new WithGuzzle(new Client(['http_errors' => false, 'verify' => $caPath]), $clock);
        $keys = new GooglePublicKeys(new WithPsr6Cache($innerKeys, $cache, $clock), $clock);
        $verifier = new IdTokenVerifier(new WithLcobucciJWT($projectId, $keys, $clock));

        $token = $verifier->verifyIdTokenWithLeeway($idToken, 60);
        $payload = $token->payload();
        $uid = (string) ($payload['sub'] ?? '');
        $email = strtolower((string) ($payload['email'] ?? ''));

        if ($uid === '' || $email === '') {
            throw new RuntimeException('Token Firebase tidak memiliki identitas UID atau email.');
        }

        $userRecord = $this->auth()->getUser($uid);
        if ($userRecord->disabled) {
            throw new RuntimeException('Akun Firebase sedang dinonaktifkan.');
        }

        $authTime = (int) ($payload['auth_time'] ?? 0);
        if ($userRecord->tokensValidAfterTime !== null && $authTime > 0) {
            if ($authTime + 60 < $userRecord->tokensValidAfterTime->getTimestamp()) {
                throw new RuntimeException('Token autentikasi Firebase sudah dicabut.');
            }
        }

        return [
            'uid' => $uid,
            'email' => $email,
            'name' => isset($payload['name']) ? (string) $payload['name'] : null,
            'email_verified' => (bool) ($payload['email_verified'] ?? false),
        ];
    }

    private function auth(): Auth
    {
        if (! $this->isConfigured()) {
            throw new RuntimeException('Kredensial Firebase Admin belum dikonfigurasi.');
        }

        $caPath = $this->fallbackCaBundlePath();
        if ($caPath !== null) {
            $credentials = $this->resolveCredentialsPath((string) config('firebase.projects.app.credentials'));
            $options = HttpClientOptions::default()->withGuzzleConfigOption('verify', $caPath);

            return (new Factory)
                ->withServiceAccount($credentials)
                ->withHttpClientOptions($options)
                ->createAuth();
        }

        return app(Auth::class);
    }

    private function fallbackCaBundlePath(): ?string
    {
        if (! empty(ini_get('curl.cainfo')) || ! empty(ini_get('openssl.cafile'))) {
            return null;
        }

        return collect([
            env('FIREBASE_CA_BUNDLE'),
            'C:\xampp\apache\bin\curl-ca-bundle.crt',
        ])->first(fn ($p) => is_string($p) && $p !== '' && is_file($p));
    }

    private function resolveCredentialsPath(string $credentials): string
    {
        return str_starts_with($credentials, '/') || preg_match('/^[A-Za-z]:\\\\/', $credentials)
            ? $credentials
            : base_path($credentials);
    }
}
