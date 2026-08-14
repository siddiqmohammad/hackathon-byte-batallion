import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { problemsApi, teamsApi } from "../api/services";
import { Alert, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { ProblemStatementResponse, TeamMemberResponse, TeamResponse } from "../types";

export default function TeamDetailPage() {
  const { id } = useParams();
  const teamId = Number(id);
  const [team, setTeam] = useState<TeamResponse | null>(null);
  const [members, setMembers] = useState<TeamMemberResponse[]>([]);
  const [problems, setProblems] = useState<ProblemStatementResponse[]>([]);
  const [problemId, setProblemId] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");

  const load = () => {
    setLoading(true);
    Promise.all([teamsApi.get(teamId), teamsApi.members(teamId), problemsApi.list()])
      .then(([t, m, p]) => {
        setTeam(t);
        setMembers(m ?? []);
        setProblems(p ?? []);
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  };

  useEffect(load, [teamId]);

  async function selectProblem() {
    setError(""); setOk("");
    try {
      await teamsApi.selectProblem(teamId, Number(problemId));
      setOk("Problem statement selected.");
      load();
    } catch (e) { setError(errorMessage(e)); }
  }

  async function leave() {
    if (!confirm("Leave this team?")) return;
    try { await teamsApi.leave(teamId); setOk("You left the team."); load(); }
    catch (e) { setError(errorMessage(e)); }
  }

  if (loading) return <Loading />;
  if (!team) return <Empty label="Team not found." />;

  return (
    <>
      <PageHeader title={team.teamName} subtitle={`Invite code ${team.teamCode}`} />
      <Alert>{error}</Alert>
      <Alert kind="ok">{ok}</Alert>
      <div className="grid two">
        <Card>
          <h2>Members ({team.currentSize}/{team.maxSize})</h2>
          {members.length === 0 ? <Empty label="No members yet." /> : (
            <table className="table">
              <thead><tr><th>Name</th><th>Email</th><th>Role</th></tr></thead>
              <tbody>
                {members.map((m) => (
                  <tr key={m.userId}><td>{m.name}</td><td>{m.email}</td><td>{m.memberRole}</td></tr>
                ))}
              </tbody>
            </table>
          )}
          <div className="row">
            <button className="btn danger" onClick={leave}>Leave team</button>
            <Link className="btn ghost" to="/teams">Back to teams</Link>
          </div>
        </Card>
        <Card>
          <h2>Problem statement</h2>
          <p className="muted">{team.problemStatement?.title ?? "Not selected yet"}</p>
          <div className="row">
            <select value={problemId} onChange={(e) => setProblemId(e.target.value)}>
              <option value="">Choose a problem…</option>
              {problems.map((p) => <option key={p.id} value={p.id}>{p.title}</option>)}
            </select>
            <button className="btn" disabled={!problemId} onClick={selectProblem}>Select</button>
          </div>
        </Card>
      </div>
    </>
  );
}
