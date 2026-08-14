import { useEffect, useState } from "react";
import { adminApi, analyticsApi, judgesApi, submissionsApi } from "../api/services";
import { Alert, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { AnalyticsPoint, DashboardResponse, SubmissionResponse } from "../types";

export default function AdminPage() {
  const [stats, setStats] = useState<DashboardResponse | null>(null);
  const [registrations, setRegistrations] = useState<AnalyticsPoint[]>([]);
  const [byTrack, setByTrack] = useState<AnalyticsPoint[]>([]);
  const [subs, setSubs] = useState<SubmissionResponse[]>([]);
  const [judgeId, setJudgeId] = useState("");
  const [submissionId, setSubmissionId] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");

  useEffect(() => {
    Promise.allSettled([
      adminApi.dashboard(), analyticsApi.registrations(),
      analyticsApi.teamsByTrack(), submissionsApi.list(),
    ]).then(([d, r, t, s]) => {
      if (d.status === "fulfilled") setStats(d.value);
      if (r.status === "fulfilled") setRegistrations(r.value ?? []);
      if (t.status === "fulfilled") setByTrack(t.value ?? []);
      if (s.status === "fulfilled") setSubs(s.value ?? []);
      const bad = [d, r, t, s].find((x) => x.status === "rejected");
      if (bad && bad.status === "rejected") setError(errorMessage(bad.reason));
    }).finally(() => setLoading(false));
  }, []);

  async function assign() {
    setError(""); setOk("");
    try {
      await judgesApi.assign({ judgeId: Number(judgeId), submissionId: Number(submissionId) });
      setOk("Judge assigned.");
    } catch (e) { setError(errorMessage(e)); }
  }

  if (loading) return <Loading />;

  const cells: [string, number][] = stats
    ? [
        ["Participants", stats.totalParticipants], ["Teams", stats.totalTeams],
        ["Submissions", stats.totalSubmissions], ["Judges", stats.totalJudges],
        ["Submitted", stats.submittedProjects], ["Pending", stats.pendingSubmissions],
        ["Evaluated", stats.evaluatedSubmissions],
      ]
    : [];

  return (
    <>
      <PageHeader title="Organizer dashboard" subtitle="Live counts, analytics and judge assignment." />
      <Alert>{error}</Alert>
      <Alert kind="ok">{ok}</Alert>
      <div className="grid stats">
        {cells.map(([label, value]) => (
          <Card key={label}><div className="stat">{value}</div><div className="muted">{label}</div></Card>
        ))}
      </div>
      <div className="grid two">
        <Card>
          <h2>Assign a judge</h2>
          <div className="row">
            <input placeholder="Judge user id" value={judgeId} onChange={(e) => setJudgeId(e.target.value)} />
            <select value={submissionId} onChange={(e) => setSubmissionId(e.target.value)}>
              <option value="">Submission…</option>
              {subs.map((s) => <option key={s.id} value={s.id}>#{s.id} · {s.teamName}</option>)}
            </select>
            <button className="btn" disabled={!judgeId || !submissionId} onClick={assign}>Assign</button>
          </div>
        </Card>
        <Card>
          <h2>Registrations trend</h2>
          {registrations.length === 0 ? <Empty label="No data yet." /> : (
            <table className="table">
              <thead><tr>{Object.keys(registrations[0]).map((k) => <th key={k}>{k}</th>)}</tr></thead>
              <tbody>
                {registrations.map((row, i) => (
                  <tr key={i}>{Object.values(row).map((v, j) => <td key={j}>{String(v)}</td>)}</tr>
                ))}
              </tbody>
            </table>
          )}
        </Card>
        <Card>
          <h2>Teams by track</h2>
          {byTrack.length === 0 ? <Empty label="No data yet." /> : (
            <table className="table">
              <thead><tr>{Object.keys(byTrack[0]).map((k) => <th key={k}>{k}</th>)}</tr></thead>
              <tbody>
                {byTrack.map((row, i) => (
                  <tr key={i}>{Object.values(row).map((v, j) => <td key={j}>{String(v)}</td>)}</tr>
                ))}
              </tbody>
            </table>
          )}
        </Card>
      </div>
    </>
  );
}
