import { useEffect, useState, type FormEvent } from "react";
import { eventsApi } from "../api/services";
import { useAuth } from "../context/AuthContext";
import { Alert, Badge, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { EventResponse } from "../types";

const EMPTY = { name: "", description: "", startDate: "", endDate: "", submissionDeadline: "" };
// <input type="datetime-local"> yields 2026-08-20T09:00 — Java LocalDateTime needs seconds.
const toLdt = (v: string) => (v && v.length === 16 ? `${v}:00` : v);

export default function EventsPage() {
  const { user } = useAuth();
  const isAdmin = user?.role === "ADMIN";
  const [items, setItems] = useState<EventResponse[]>([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");

  const load = () => {
    setLoading(true);
    eventsApi.list().then((d) => setItems(d ?? []))
      .catch((e) => setError(errorMessage(e))).finally(() => setLoading(false));
  };
  useEffect(load, []);

  async function save(e: FormEvent) {
    e.preventDefault();
    setError(""); setOk("");
    const body = {
      name: form.name, description: form.description,
      startDate: toLdt(form.startDate), endDate: toLdt(form.endDate),
      submissionDeadline: toLdt(form.submissionDeadline),
    };
    try {
      if (editingId) await eventsApi.update(editingId, body);
      else await eventsApi.create(body);
      setOk("Event saved."); setForm(EMPTY); setEditingId(null); load();
    } catch (err) { setError(errorMessage(err)); }
  }

  async function remove(id: number) {
    if (!confirm("Delete this event?")) return;
    try { await eventsApi.remove(id); load(); } catch (e) { setError(errorMessage(e)); }
  }

  return (
    <>
      <PageHeader title="Events" subtitle="Schedule, deadlines and status." />
      <Alert>{error}</Alert>
      <Alert kind="ok">{ok}</Alert>
      {isAdmin && (
        <Card>
          <h2>{editingId ? "Edit event" : "New event"}</h2>
          <form className="form-grid" onSubmit={save}>
            <label>Name<input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></label>
            <label>Description<input value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></label>
            <label>Start<input type="datetime-local" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} required /></label>
            <label>End<input type="datetime-local" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} required /></label>
            <label>Submission deadline<input type="datetime-local" value={form.submissionDeadline} onChange={(e) => setForm({ ...form, submissionDeadline: e.target.value })} required /></label>
            <div className="row"><button className="btn">Save</button></div>
          </form>
        </Card>
      )}
      {loading ? <Loading /> : items.length === 0 ? <Empty label="No events yet." /> : (
        <div className="grid two">
          {items.map((ev) => (
            <Card key={ev.id}>
              <div className="row between"><h3>{ev.name}</h3><Badge>{ev.status}</Badge></div>
              <p className="muted">{ev.description}</p>
              <p className="small">Starts {new Date(ev.startDate).toLocaleString()}</p>
              <p className="small">Ends {new Date(ev.endDate).toLocaleString()}</p>
              <p className="small"><strong>Deadline {new Date(ev.submissionDeadline).toLocaleString()}</strong></p>
              {isAdmin && (
                <div className="row">
                  <button className="btn ghost" onClick={() => {
                    setEditingId(ev.id);
                    setForm({
                      name: ev.name, description: ev.description ?? "",
                      startDate: ev.startDate.slice(0, 16), endDate: ev.endDate.slice(0, 16),
                      submissionDeadline: ev.submissionDeadline.slice(0, 16),
                    });
                    window.scrollTo({ top: 0, behavior: "smooth" });
                  }}>Edit</button>
                  <button className="btn danger" onClick={() => remove(ev.id)}>Delete</button>
                </div>
              )}
            </Card>
          ))}
        </div>
      )}
    </>
  );
}
