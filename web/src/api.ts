export type Profile = { name: string; role: string };
export async function api<T>(path: string, data?: unknown): Promise<T> {
  const res = await fetch("/api/" + path, {
    method: data ? "POST" : "GET",
    headers: { "Content-Type": "application/json", "X-Talep": "web" },
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    if (res.status === 401 && !["me", "login"].includes(path))
      location.reload();
    throw new Error(
      res.status === 401
        ? "Kullanıcı adını ve parolayı kontrol edin."
        : "İşlem yapılamadı. Alanları ve yetkinizi kontrol edin.",
    );
  }
  const text = await res.text();
  return JSON.parse(text || "null") as T;
}
