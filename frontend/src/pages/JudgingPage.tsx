import { useEffect, useState } from "react";
import { judgesApi, scoresApi, submissionsApi } from "../api/services";
import { useAuth } from "../context/AuthContext";
import { Alert, Badge, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { ScoreRequest, ScoreResponse, SubmissionResponse } from "../types";

const CRITERIA: { key: keyof ScoreRequest; label: string }[] = [
  { key: "innovationScore", label: "Innovation" },
  { key: "technicalScore", label: "Technical" },
  { key: "uiuxScore", label: "UI / UX" },
  { key: "problemSolvingScore", label: "Problem solving" },
  { key: "presentationScore", label: "Presentation" },
];

const BLANK: ScoreRequest = {
  innovationScore: 5, technicalScore: 5, uiuxScore: 5,
  problemSolvingScore: 5, presentationScore: 5, comments: "",
};

export default function JudgingPage() {
  const { user } = useAuth();
  const [items, setItems] = useState<SubmissionResponse[]>([]);
  const [active, setActive] = useState<SubmissionResponse | null>(null);
  const [scores, setScores] = useState<ScoreResponse[]>([]);
  const [form, setForm] = useState<ScoreRequest>(BLANK);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");

  useEffect(() => {
    const load = user?.role === "ADMIN"
      ? submissionsApi.list().catch(() => judgesApi.assignedSubmissions())
      : judgesApi.assignedSubmissions();
    load.then((d) => setItems(d ?? []))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, [user?.role]);

  async function open(s: SubmissionResponse) {
    setActive(s); setForm(BLANK); setOk(""); setError("");
    setScores(await scoresApi.forSubmission(s.id).catch(() => []));
  }

  async function submitScore() {
    if (!active) return;
    setError(""); setOk("");
    try {
      await scoresApi.submit(active.id, form);
      setOk("Score submitted.");
      setScores(await scoresApi.forSubmission(active.id).catch(() => []));
    } catch (e) { setError(errorMessage(e)); }
  }

  if (loading) return <Loading />;

  return (
    <>
      <PageHeader title="Judging panel" subtitle="Evaluate assigned submissions across five criteria." />
      <Alert>{error}</Alert>
      <Alert kind="ok">{ok}</Alert>
      <div className="grid two">
        <Card>
          <h2>Submissions</h2>
          {items.length === 0 ? <Empty label="No submissions assigned to you yet." /> : (
            <ul className="list">
              {items.map((s) => (
                <li key={s.id}>
                  <button className={`list-item${active?.id === s.id ? " active" : ""}`} onClick={() => open(s)}>
                    <strong>{s.teamName}</strong>
                    <Badge>{s.status}</Badge>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </Card>
        <Card>
          {!active ? <Empty label="Select a submission to score." /> : (
            <>
              <h2>{active.teamName}</h2>
              <p className="small">
                <a href={active.repositoryUrl} target="_blank" rel="noreferrer">Repository</a>
                {active.demoUrl && (<> · <a href={active.demoUrl} target="_blank" rel="noreferrer">Demo</a></>)}
              </p>
              <p className="muted">{active.description}</p>
              <div className="form-grid">
                {CRITERIA.map((c) => (
                  <label key={c.key}>
                    {c.label}: {form[c.key] as number}
                    <input type="range" min={0} max={10}
                      value={form[c.key] as number}
                      onChange={(e) => setForm({ ...form, [c.key]: Number(e.target.value) })} />
                  </label>
                ))}
                <label className="span-2">
                  Comments
                  <textarea rows={3} value={form.comments}
                    onChange={(e) => setForm({ ...form, comments: e.target.value })} />
                </label>
              </div>
              <button className="btn" onClick={submitScore}>Submit score</button>
              {scores.length > 0 && (
                <>
                  <h3>Existing scores</h3>
                  <table className="table">
                    <thead><tr><th>Judge</th><th>Total</th><th>Avg</th></tr></thead>
                    <tbody>
                      {scores.map((s) => (
                        <tr key={s.id}><td>{s.judgeName}</td><td>{s.totalScore}</td><td>{s.averageScore?.toFixed(2)}</td></tr>
                      ))}
                    </tbody>
                  </table>
                </>
              )}
            </>
          )}
        </Card>
      </div>
    </>
  );
}
