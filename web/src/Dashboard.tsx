import { useState, useEffect, type FormEvent } from "react";
import { api } from "./api";
type Entry = { author: string; text: string; date: string };
export type Ticket = {
  number: string;
  title: string;
  description: string;
  unit: string;
  creator: string;
  technician: string;
  category: string;
  priority: string;
  status: string;
  label: string;
  deadline: string;
  overdue: boolean;
  comments: Entry[];
  history: Entry[];
};
type Option = { id: string; name: string };
type Unit = Option & { active: boolean };
type Account = Unit & { role: string; departmentId: string; username: string };
type Directory = { accounts: Account[]; units: Unit[] };
type Data = {
  tickets: Ticket[];
  technicians: (Option & { department: string })[];
  categories: Option[];
  priorities: Option[];
  notices: { id: string; message: string; read: boolean }[];
  directory: Directory | null;
};
type Save = (
  path: string,
  body: unknown,
  form?: HTMLFormElement,
) => Promise<void>;
const roles: Record<string, string> = {
  PERSONNEL: "Personel",
  TECHNICIAN: "Teknisyen",
  UNIT_MANAGER: "Birim yöneticisi",
  ADMIN: "Sistem yöneticisi",
};
function options(items: Option[]) {
  return items.map((o) => (
    <option key={o.id} value={o.id}>
      {o.name}
    </option>
  ));
}
function values(e: FormEvent<HTMLFormElement>) {
  e.preventDefault();
  return Object.fromEntries(new FormData(e.currentTarget));
}
function DirectoryPanel({
  directory,
  save,
}: {
  directory: Directory;
  save: Save;
}) {
  const [unit, pickUnit] = useState<Unit>();
  const [user, pickUser] = useState<Account>();
  return (
    <details>
      <summary>Kullanıcı ve birim yönetimi</summary>
      <div className="columns">
        <form
          key={unit?.id || "newUnit"}
          onSubmit={(e) => {
            const f = values(e);
            save(
              "units",
              { ...f, id: unit?.id, active: !!f.active },
              e.currentTarget,
            );
          }}
        >
          <label>
            Birim
            <select
              value={unit?.id || ""}
              onChange={(e) =>
                pickUnit(directory.units.find((u) => u.id === e.target.value))
              }
            >
              <option value="">Yeni birim</option>
              {options(directory.units)}
            </select>
          </label>
          <label>
            Birim adı
            <input name="name" defaultValue={unit?.name} required />
          </label>
          <label>
            <span>
              <input
                type="checkbox"
                name="active"
                defaultChecked={unit?.active ?? true}
              />{" "}
              Aktif birim
            </span>
          </label>
          <button>Birimi kaydet</button>
        </form>
        <form
          key={user?.id || "newUser"}
          onSubmit={(e) => {
            const { password, ...f } = values(e);
            save(
              "accounts",
              { account: { ...f, id: user?.id, active: !!f.active }, password },
              e.currentTarget,
            );
          }}
        >
          <label>
            Hesap
            <select
              value={user?.id || ""}
              onChange={(e) =>
                pickUser(
                  directory.accounts.find((u) => u.id === e.target.value),
                )
              }
            >
              <option value="">Yeni kullanıcı</option>
              {options(
                directory.accounts.map((u) => ({ ...u, name: u.username })),
              )}
            </select>
          </label>
          <label>
            Kullanıcı adı
            <input
              name="username"
              defaultValue={user?.username}
              readOnly={!!user}
              required
            />
          </label>
          <label>
            Ad soyad
            <input name="name" defaultValue={user?.name} required />
          </label>
          <label>
            Rol
            <select name="role" defaultValue={user?.role}>
              {options(
                Object.entries(roles).map(([id, name]) => ({ id, name })),
              )}
            </select>
          </label>
          <label>
            Bağlı birim
            <select
              name="departmentId"
              defaultValue={user?.departmentId}
              required
            >
              {options(directory.units)}
            </select>
          </label>
          <label>
            Yeni parola
            <input
              name="password"
              type="password"
              autoComplete="new-password"
              minLength={10}
              required={!user}
              placeholder="En az 10 karakter"
            />
          </label>
          <label>
            <span>
              <input
                type="checkbox"
                name="active"
                defaultChecked={user?.active ?? true}
              />{" "}
              Aktif kullanıcı
            </span>
          </label>
          <button>Hesabı kaydet</button>
        </form>
      </div>
    </details>
  );
}
function TicketCard({
  r,
  data,
  role,
  save,
}: {
  r: Ticket;
  data: Data;
  role: string;
  save: Save;
}) {
  const manager = ["ADMIN", "UNIT_MANAGER"].includes(role);
  const open = r.status === "CREATED";
  const canAssign =
    manager && ["CREATED", "APPROVED", "ASSIGNED"].includes(r.status);
  function action(status: string, label: string) {
    return (
      <button onClick={() => save("action", { number: r.number, status })}>
        {label}
      </button>
    );
  }
  return (
    <details>
      <summary>
        <small>{r.number}</small> {r.title} <b>{r.label}</b>
      </summary>
      <p>{r.description}</p>
      <p>
        {r.unit} · {r.creator} · {r.category} · {r.priority}
      </p>
      <p>
        Teknisyen: {r.technician || "Atanmadı"} · Hedef:{" "}
        {new Date(r.deadline).toLocaleString("tr-TR")}{" "}
        {r.overdue && "• Gecikti"}
      </p>
      <div className="actions">
        {manager && open && (
          <>
            {action("APPROVED", "Onayla")}
            {action("REJECTED", "Reddet")}
          </>
        )}
        {role === "TECHNICIAN" &&
          (["ASSIGNED", "WAITING_FOR_PART"].includes(r.status)
            ? action("IN_PROGRESS", "İşleme al")
            : r.status === "IN_PROGRESS" && (
                <>
                  {action("WAITING_FOR_PART", "Parça bekle")}
                  {action("COMPLETED", "Tamamla")}
                </>
              ))}
        {((open && role === "PERSONNEL") ||
          (manager &&
            !["COMPLETED", "REJECTED", "CANCELLED"].includes(r.status))) &&
          action("CANCELLED", "İptal et")}
      </div>
      {canAssign && (
        <form
          className="actions"
          onSubmit={(e) => save("action", { number: r.number, ...values(e) })}
        >
          <select aria-label="Teknisyen" name="technician" required>
            <option value="">Teknisyen seçin</option>
            {options(data.technicians.filter((t) => t.department === r.unit))}
          </select>
          <button>Ata</button>
        </form>
      )}
      <h3>İşlem geçmişi ve yorumlar</h3>
      {[...r.history, ...r.comments]
        .sort((a, b) => a.date.localeCompare(b.date))
        .map((c, i) => (
          <p key={i}>
            <strong>{c.author}</strong> ·{" "}
            {new Date(c.date).toLocaleString("tr-TR")} — {c.text}
          </p>
        ))}
      <form
        className="actions"
        onSubmit={(e) =>
          save("action", { number: r.number, ...values(e) }, e.currentTarget)
        }
      >
        <input
          aria-label="Yorum"
          name="comment"
          placeholder="Yorum yazın"
          required
          maxLength={2000}
        />
        <button>Yorum ekle</button>
      </form>
    </details>
  );
}
export function Dashboard({ role }: { role: string }) {
  const [query, search] = useState("");
  const [filters, filter] = useState<Record<string, string>>({});
  const [late, onlyLate] = useState(false);
  const [data, set] = useState<Data>();
  const [message, notice] = useState("");
  const [error, fail] = useState("");
  async function refresh() {
    set(await api<Data>("dashboard"));
  }
  useEffect(() => {
    refresh().catch((e) => fail(e.message));
  }, []);
  const save: Save = async (path, body, form) => {
    try {
      notice("");
      fail("");
      await api(path, body);
      await refresh();
      notice("Değişiklik kaydedildi.");
      if (path === "accounts" || path === "units") {
        const password = form?.querySelector<HTMLInputElement>(
          "input[type=password]",
        );
        if (password) password.value = "";
      } else form?.reset();
    } catch (e) {
      fail((e as Error).message);
    }
  };
  if (!data) return <main>{error || "Yükleniyor…"}</main>;
  const fields = {
    unit: "Birim",
    label: "Durum",
    priority: "Öncelik",
    category: "Kategori",
    technician: "Teknisyen",
  };
  const keys = Object.keys(fields) as (keyof typeof fields)[];
  const rows = data.tickets
    .filter(
      (r) =>
        (!late || r.overdue) &&
        keys.every((k) => !filters[k] || filters[k] === r[k]) &&
        [r.number, r.title, r.description, r.creator]
          .join(" ")
          .toLocaleLowerCase("tr")
          .includes(query.trim().toLocaleLowerCase("tr")),
    )
    .sort((a, b) => b.number.localeCompare(a.number, "tr", { numeric: true }));
  const counts = {
    Toplam: rows.length,
    Açık: rows.filter(
      (r) => !["REJECTED", "COMPLETED", "CANCELLED"].includes(r.status),
    ).length,
    Geciken: rows.filter((r) => r.overdue).length,
    Tamamlanan: rows.filter((r) => r.status === "COMPLETED").length,
  };

  return (
    <main>
      <small>{roles[role]}</small>
      <div className="heading">
        <h1>Talep merkezi</h1>
        <button
          onClick={() =>
            refresh()
              .then(() => notice("Liste yenilendi."))
              .catch((e) => fail(e.message))
          }
        >
          Yenile
        </button>
      </div>
      {message && !error && <p role="status">{message}</p>}
      {error && <p role="alert">{error}</p>}
      {data.directory && (
        <DirectoryPanel directory={data.directory} save={save} />
      )}
      <details>
        <summary>
          Bildirimler ({data.notices.filter((n) => !n.read).length} okunmadı)
        </summary>
        {!data.notices.length && <p>Henüz bildirim yok.</p>}
        {data.notices.map((n) => (
          <p key={n.id}>
            {n.message}{" "}
            {!n.read && (
              <button onClick={() => save("read/" + n.id, {})}>
                Okundu işaretle
              </button>
            )}
          </p>
        ))}
      </details>
      {role === "PERSONNEL" && (
        <details>
          <summary>Yeni talep oluştur</summary>
          <form onSubmit={(e) => save("requests", values(e), e.currentTarget)}>
            <label>
              Başlık
              <input name="title" required />
            </label>
            <label>
              Açıklama
              <textarea name="description" required />
            </label>
            <label>
              Kategori
              <select name="category">{options(data.categories)}</select>
            </label>
            <label>
              Öncelik<select name="priority">{options(data.priorities)}</select>
            </label>
            <button>Talep oluştur</button>
          </form>
        </details>
      )}
      <h2>Talepler</h2>
      <div className="filters">
        <input
          aria-label="Ara"
          placeholder="No, başlık, açan kişi…"
          value={query}
          onChange={(e) => search(e.target.value)}
        />
        {keys.map((k) => (
          <select
            key={k}
            aria-label={fields[k]}
            value={filters[k] || ""}
            onChange={(e) => filter({ ...filters, [k]: e.target.value })}
          >
            <option value="">{fields[k]}</option>
            {Array.from(new Set(data.tickets.map((r) => r[k])))
              .filter(Boolean)
              .map((v) => (
                <option key={v}>{v}</option>
              ))}
          </select>
        ))}
        <label>
          <span>
            <input
              type="checkbox"
              checked={late}
              onChange={(e) => onlyLate(e.target.checked)}
            />{" "}
            Gecikenler
          </span>
        </label>
        <button
          onClick={() => {
            search("");
            filter({});
            onlyLate(false);
          }}
        >
          Temizle
        </button>
      </div>
      <section className="stats">
        {Object.entries(counts).map(([k, n]) => (
          <article key={k}>
            {k}
            <strong>{n}</strong>
          </article>
        ))}
      </section>
      <details>
        <summary>Birimlere göre talep dağılımı</summary>
        {Array.from(new Set(rows.map((r) => r.unit))).map((unit) => {
          const n = rows.filter((r) => r.unit === unit).length;
          return (
            <p key={unit}>
              {unit} · {n} <progress value={n} max={rows.length} />
            </p>
          );
        })}
        {!rows.length && "Veri yok."}
      </details>
      {rows.map((r) => (
        <TicketCard key={r.number} r={r} data={data} role={role} save={save} />
      ))}
      {!rows.length && <p>Görüntülenecek talep yok.</p>}
    </main>
  );
}
