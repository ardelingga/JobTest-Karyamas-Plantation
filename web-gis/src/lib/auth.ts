const BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:3001";

// ─── Cookie helpers ────────────────────────────────────────────────────────────

export function setCookie(name: string, value: string, days = 7): void {
  if (typeof document === "undefined") return;
  const expires = new Date(Date.now() + days * 864e5).toUTCString();
  document.cookie = `${name}=${encodeURIComponent(value)};expires=${expires};path=/;SameSite=Lax`;
}

export function getCookie(name: string): string | null {
  if (typeof document === "undefined") return null;
  const match = document.cookie.match(new RegExp(`(?:^|; )${name}=([^;]*)`));
  return match ? decodeURIComponent(match[1]) : null;
}

export function deleteCookie(name: string): void {
  if (typeof document === "undefined") return;
  document.cookie = `${name}=;expires=Thu, 01 Jan 1970 00:00:00 GMT;path=/`;
}

// ─── Token management ──────────────────────────────────────────────────────────

export function saveTokens(accessToken: string, refreshToken: string): void {
  // Cookie expiry = 7 days (client-side visibility window).
  // The JWT access_token itself expires in 1 hour — API calls handle refresh.
  setCookie("access_token", accessToken, 7);
  setCookie("refresh_token", refreshToken, 7);
}

export function clearTokens(): void {
  deleteCookie("access_token");
  deleteCookie("refresh_token");
}

export function getAccessToken(): string | null {
  return getCookie("access_token");
}

export function getRefreshToken(): string | null {
  return getCookie("refresh_token");
}

// ─── Types ─────────────────────────────────────────────────────────────────────

export interface AuthUser {
  id: number;
  name: string;
  email: string;
  created_at: string;
  updated_at: string;
}

interface AuthApiData {
  access_token: string;
  refresh_token: string;
  user: AuthUser;
}

// ─── Auth API calls ────────────────────────────────────────────────────────────

async function parseAuthResponse(res: Response): Promise<AuthApiData> {
  const json = await res.json();
  if (!res.ok) throw new Error(json.message || "Request failed");
  return json.data as AuthApiData;
}

export async function apiLogin(
  email: string,
  password: string
): Promise<{ tokens: { access: string; refresh: string }; user: AuthUser }> {
  const res = await fetch(`${BASE_URL}/api/v1/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password }),
  });
  const data = await parseAuthResponse(res);
  return {
    tokens: { access: data.access_token, refresh: data.refresh_token },
    user: data.user,
  };
}

export async function apiRegister(
  name: string,
  email: string,
  password: string
): Promise<{ tokens: { access: string; refresh: string }; user: AuthUser }> {
  const res = await fetch(`${BASE_URL}/api/v1/auth/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ name, email, password }),
  });
  const data = await parseAuthResponse(res);
  return {
    tokens: { access: data.access_token, refresh: data.refresh_token },
    user: data.user,
  };
}

export async function apiRefreshAccessToken(): Promise<string> {
  const refreshToken = getRefreshToken();
  if (!refreshToken) throw new Error("No refresh token");

  const res = await fetch(`${BASE_URL}/api/v1/auth/refresh-token`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ refresh_token: refreshToken }),
  });
  const data = await parseAuthResponse(res);
  saveTokens(data.access_token, data.refresh_token);
  return data.access_token;
}

export async function apiGetProfile(accessToken?: string): Promise<AuthUser> {
  const token = accessToken ?? getAccessToken();
  const res = await fetch(`${BASE_URL}/api/v1/auth/profile`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  const json = await res.json();
  if (!res.ok) throw new Error(json.message || "Failed to get profile");
  return json.data as AuthUser;
}
