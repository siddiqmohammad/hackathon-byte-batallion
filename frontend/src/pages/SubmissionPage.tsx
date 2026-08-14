import { useEffect, useState, type FormEvent } from "react";
import { submissionsApi, teamsApi } from "../api/services";
import { useAuth } from "../context/AuthContext";
import { Alert, Badge, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { SubmissionResponse, TeamResponse } from "../types";

export default function SubmissionPage() {
  const { user } = useAuth();
  const [team, setTeam] = useState<TeamResponse | null>(null);
  const [submission, setSubmission] = useState<SubmissionResponse | null>(null);
  const [form, setForm] = useState({ repositoryUrl: "", description: "", demoUrl: "" });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");

  useEffect(() => {
    (async () => {
      try {
        const teams = await teamsApi.list();
        const mine = (teams ?? []).find(
          (t) => t.teamLeadId === user?.id || t.members?.some((m) => m.userId === user?.id),
        ) ?? teams?.[0] ?? null;
        setTeam(mine);
        if (mine) {
          const s = await submissionsApi.byTeam(mine.id).catch(() => null);
          if (s) {
            setSubmission(s);
            setForm({ repositoryUrl: s.repositoryUrl, description: s.description, demoUrl: s.demoUrl ?? "" });
          }
        }
      } catch (e) { setError(errorMessage(e)); }
      finally { setLoading(false); }
    })();
  }, [user?.id]);

  async function saveDraft(e: FormEvent) {
    e.preventDefault();
    setError(""); setOk("");
    try {
      const payload = { ...form, demoUrl: form.demoUrl || undefined };
      const saved = submission
        ? await submissionsApi.update(submission.id, payload)
        : await submissionsApi.saveDraft(payload);
      setSubmission(saved);
      setOk("Draft saved.");
    } catch (err) { setError(errorMessage(err)); }
  }

  async function finalSubmit() {
    if (!submission) return;
    if (!confirm("Final submit locks your project. Continue?")) return;
    try {
      setSubmission(await submissionsApi.finalSubmit(submission.id));
      setOk("Final submission completed.");
    } catch (err) { setError(errorMessage(err)); }
  }

  if (loading) return <Loading />;
  if (!team) return <Empty label="Join or create a team before submitting a project." />;

  const locked = submission ? ["LOCKED", "UNDER_REVIEW", "EVALUATED"].includes(submission.status) : false;

  return (
    <>
      <PageHeader title="Project submission" subtitle={`Team ${team.teamName}`} />
      <Alert>{error}</Alert>
      <Alert kind="ok">{ok}</Alert>
      <Card>
        <div className="row between">
          <h2>{submission ? "Your submission" : "Create a draft"}</h2>
          {submission && <Badge>{submission.status}</Badge>}
        </div>
        <form className="form-grid" onSubmit={saveDraft}>
          <label className="span-2">
            Repository URL
            <input value={form.repositoryUrl} disabled={locked}
              onChange={(e) => setForm({ ...form, repositoryUrl: e.target.value })}
              placeholder="https://github.com/team/project" required />
          </label>
          <label className="span-2">
            Demo URL
            <input value={form.demoUrl} disabled={locked}
              onChange={(e) => setForm({ ...form, demoUrl: e.target.value })}
              placeholder="https://demo.example.com" />
          </label>
          <label className="span-2">
            Description
            <textarea rows={5} value={form.description} disabled={locked}
              onChange={(e) => setForm({ ...form, description: e.target.value })} required />
          </label>
          <div className="row">
            <button className="btn" disabled={locked}>Save draft</button>
            <button type="button" className="btn primary" disabled={!submission || locked} onClick={finalSubmit}>
              Final submit
            </button>
          </div>
        </form>
        {locked && <p className="muted small">This submission is locked and can no longer be edited.</p>}
      </Card>
    </>
  );
}
