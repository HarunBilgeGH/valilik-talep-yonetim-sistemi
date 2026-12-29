import { Dashboard } from "./Dashboard";
import { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import { api, type Profile } from "./api";
import "./style.css";
function App() {
  const [user, setUser] = useState<Profile | null>(null);
  const [error, fail] = useState("");
  useEffect(() => {
    api<Profile>("me")
      .then(setUser)
      .catch(() => setUser(null));
  }, []);
  if (user)
    return (
      <>
        <header>
          <strong>Valilik / Talep Yönetimi</strong>
          <span>{user.name}</span>
          <button
            onClick={() =>
              api("logout", {})
                .then(() => setUser(null))
                .catch((e) => fail(e.message))
            }
          >
            Çıkış
          </button>
        </header>
        <Dashboard role={user.role} />
      </>
    );
  return (
    <div className="login">
      <form
        onSubmit={async (e) => {
          e.preventDefault();
          try {
            setUser(
              await api<Profile>(
                "login",
                Object.fromEntries(new FormData(e.currentTarget)),
              ),
            );
            fail("");
          } catch (e) {
            fail((e as Error).message);
          }
        }}
      >
        <small>VALİLİK • KURUM İÇİ DESTEK</small>
        <h1>Talep Yönetimi</h1>
        <label>
          Kullanıcı adı
          <input name="username" autoComplete="username" required />
        </label>
        <label>
          Parola
          <input
            name="password"
            type="password"
            autoComplete="current-password"
            required
          />
        </label>
        {error && <p role="alert">{error}</p>}
        <button>Giriş yap</button>
      </form>
    </div>
  );
}
createRoot(document.getElementById("root")!).render(<App />);
