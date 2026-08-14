import { useEffect, useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { teamsApi } from "../api/services";
import { Alert, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { TeamResponse } from "../types";

export default function TeamsPage() {
  const [teams, setTeams] = useState<TeamResponse[]>([]);
  const [search, setSearch] = useState("");
  const [technology, setTechnology] = useState("");
  const [availableOnly, setAvailableOnly] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");
  const [teamName, setTeamName] = useState("");
  const [teamCode, setTeamCode] = useState("");

  const load = () => {
    setLoading(true);
    teamsApi
      .list({
        search: search || undefined,
        technology: technology || undefined,
        availableOnly,
      })
      .then((d) => setTeams(d ?? []))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [availableOnly]);

  async function createTeam(e: FormEvent) {
    e.preventDefault();
    setError("");
    setOk("");
    try {
      const team = await teamsApi.create({ teamName });
      setOk(`Team created. Share code ${team.teamCode} with your teammates.`);
      setTeamName("");
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function join(team: TeamResponse) {
    setError("");
    setOk("");
    try {
      await teamsApi.join(team.id, teamCode ? { teamCode } : undefined);
      setOk(`Joined ${team.teamName}.`);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <PageHeader title="Teams" subtitle="Create a team, or join one that has open slots." />
      <Alert>{error}</Alert>
      <Alert kind="ok">{ok}</Alert>

      <div className="grid two">
        <Card>
          <h2>Create a team</h2>
          <form className="row" onSubmit={createTeam}>
            <input
              placeholder="Team name"
              value={teamName}
              onChange={(e) => setTeamName(e.target.value)}
              required
            />
            <button className="btn">Create</button>
          </form>
        </Card>
        <Card>
          <h2>Join with a code</h2>
          <p className="muted small">
            Enter the invite code, then press Join on the team card below.
          </p>
          <input
            placeholder="Team code"
            value={teamCode}
            onChange={(e) => setTeamCode(e.target.value.toUpperCase())}
          />
        </Card>
      </div>

      <div className="toolbar">
        <input placeholder="Search teams" value={search} onChange={(e) => setSearch(e.target.value)} />
        <input
          placeholder="Technology"
          value={technology}
          onChange={(e) => setTechnology(e.target.value)}
        />
        <label className="check">
          <input
            type="checkbox"
            checked={availableOnly}
            onChange={(e) => setAvailableOnly(e.target.checked)}
          />
          Open slots only
        </label>
        <button className="btn" onClick={load}>
          Search
        </button>
      </div>

      {loading ? (
        <Loading />
      ) : teams.length === 0 ? (
        <Empty label="No teams match your filters." />
      ) : (
        <div className="grid two">
          {teams.map((t) => (
            <Card key={t.id}>
              <div className="row between">
                <h3>
                  <Link to={`/teams/${t.id}`}>{t.teamName}</Link>
                </h3>
                <span className="badge">{t.teamCode}</span>
              </div>
              <p className="muted small">Lead: {t.teamLeadName}</p>
              <p className="small">
                {t.currentSize}/{t.maxSize} members · {t.availableSlots} slot(s) free
              </p>
              <p className="small muted">
                Problem: {t.problemStatement?.title ?? "Not selected yet"}
              </p>
              <div className="row">
                <button className="btn" disabled={!t.available} onClick={() => join(t)}>
                  {t.available ? "Join" : "Full"}
                </button>
                <Link className="btn ghost" to={`/teams/${t.id}`}>
                  Details
                </Link>
              </div>
            </Card>
          ))}
        </div>
      )}
    </>
  );
}
