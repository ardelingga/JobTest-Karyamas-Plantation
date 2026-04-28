import { getAccessToken, apiRefreshAccessToken, clearTokens } from "./auth";

const BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:3001";

// Deduplicates concurrent refresh calls so only one request is made at a time.
let refreshPromise: Promise<string> | null = null;

/**
 * Authenticated fetch wrapper.
 * - Automatically attaches the Bearer access token.
 * - On 401: refreshes the token once and retries the original request.
 * - On refresh failure: clears tokens and redirects to /login.
 */
export async function apiFetch(
  path: string,
  options: RequestInit = {}
): Promise<Response> {
  const url = path.startsWith("http") ? path : `${BASE_URL}${path}`;

  const headers = new Headers(options.headers);
  if (!headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }

  const accessToken = getAccessToken();
  if (accessToken) headers.set("Authorization", `Bearer ${accessToken}`);

  let response = await fetch(url, { ...options, headers });

  if (response.status === 401) {
    try {
      if (!refreshPromise) {
        refreshPromise = apiRefreshAccessToken().finally(() => {
          refreshPromise = null;
        });
      }
      const newToken = await refreshPromise;
      headers.set("Authorization", `Bearer ${newToken}`);
      response = await fetch(url, { ...options, headers });
    } catch {
      clearTokens();
      if (typeof window !== "undefined") {
        window.location.href = "/login";
      }
    }
  }

  return response;
}
