import { useEffect, useState, type FormEvent } from "react";
import { problemsApi } from "../api/services";
import { useAuth } from "../context/AuthContext";
import { Alert, Badge, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { ProblemStatementResponse } from "../types";

const EMPTY = { title: "", description: "", track: "", difficulty: "EASY", active: true };

export default function ProblemsPage() {
  const { user } = useAuth();
  const isAdmin = user?.role === "ADMIN";
  const [items, setItems] = useState<ProblemStatementResponse[]>([]);
  const [track, setTrack] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState<number | null>(null);

  const load = (t?: string) => {
    setLoading(true);
    problemsApi
      .list(t || undefined)
      .then((d) => setItems(d ?? []))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  };

  useEffect(() => load(), []);

  async function save(e: FormEvent) {
    e.preventDefault();
    setError("");
    setOk("");
    try {
      if (editingId) await problemsApi.update(editingId, form);
      else await problemsApi.create(form);
      setOk(editingId ? "Problem updated." : "Problem created.");
      setForm(EMPTY);
      setEditingId(null);
      load(track);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function remove(id: number) {
    if (!confirm("Delete this problem statement?")) return;
    try {
      await problemsApi.remove(id);
      load(track);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <PageHeader title="Problem statements" subtitle="Browse tracks and pick your challenge." />
      <Alert>{error}</Alert>
      <Alert kind="ok">{ok}</Alert>

      <div className="toolbar">
        <input
          placeholder="Filter by track"
          value={track}
          onChange={(e) => setTrack(e.target.value)}
        />
        <button className="btn" onClick={() => load(track)}>
          Apply
        </button>
        <button
          className="btn ghost"
          onClick={() => {
            setTrack("");
            load();
          }}
        >
          Reset
        </button>
      </div>

      {isAdmin && (
        <Card>
          <h2>{editingId ? "Edit problem" : "New problem"}</h2>
          <form className="form-grid" onSubmit={save}>
            <label>
              Title
              <input
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                required
              />
            </label>
            <label>
              Track
              <input
                value={form.track}
                onChange={(e) => setForm({ ...form, track: e.target.value })}
              />
            </label>
            <label>
              Difficulty
              <select
                value={form.difficulty}
                onChange={(e) => setForm({ ...form, difficulty: e.target.value })}
              >
                <option>EASY</option>
                <option>MEDIUM</option>
                <option>HARD</option>
              </select>
            </label>
            <label className="span-2">
              Description
              <textarea
                rows={3}
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                required
              />
            </label>
            <div className="row">
              <button className="btn">{editingId ? "Save changes" : "Create"}</button>
              {editingId && (
                <button
                  type="button"
                  className="btn ghost"
                  onClick={() => {
                    setEditingId(null);
                    setForm(EMPTY);
                  }}
                >
                  Cancel
                </button>
              )}
            </div>
          </form>
        </Card>
      )}

      {loading ? (
        <Loading />
      ) : items.length === 0 ? (
        <Empty label="No problem statements published yet." />
      ) : (
        <div className="grid two">
          {items.map((p) => (
            <Card key={p.id}>
              <div className="row between">
                <h3>{p.title}</h3>
                {p.difficulty && <Badge>{p.difficulty}</Badge>}
              </div>
              <p className="muted small">{p.track ?? "General track"}</p>
              <p>{p.description}</p>
              {isAdmin && (
                <div className="row">
                  <button
                    className="btn ghost"
                    onClick={() => {
                      setEditingId(p.id);
                      setForm({
                        title: p.title,
                        description: p.description,
                        track: p.track ?? "",
                        difficulty: p.difficulty ?? "EASY",
                        active: p.active ?? true,
                      });
                      window.scrollTo({ top: 0, behavior: "smooth" });
                    }}
                  >
                    Edit
                  </button>
                  <button className="btn danger" onClick={() => remove(p.id)}>
                    Delete
                  </button>
                </div>
              )}
            </Card>
          ))}
        </div>
      )}
    </>
  );
}
