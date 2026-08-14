import { useEffect, useState } from "react";
import { leaderboardApi } from "../api/services";
import { Alert, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { LeaderboardEntryResponse } from "../types";

export default function LeaderboardPage() {
  const [rows, setRows] = useState<LeaderboardEntryResponse[]>([]);
  const [track, setTrack] = useState("");
  const [sort, setSort] = useState<"asc" | "desc">("desc");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = () => {
    setLoading(true);
    leaderboardApi.list({ track: track || undefined, sort })
      .then((d) => setRows(d ?? []))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  };

  useEffect(load, [sort]);

  return (
    <>
      <PageHeader title="Leaderboard" subtitle="Ranking is recalculated from judge scores." />
      <Alert>{error}</Alert>
      <div className="toolbar">
        <input placeholder="Filter by track" value={track} onChange={(e) => setTrack(e.target.value)} />
        <select value={sort} onChange={(e) => setSort(e.target.value as "asc" | "desc")}>
          <option value="desc">Highest first</option>
          <option value="asc">Lowest first</option>
        </select>
        <button className="btn" onClick={load}>Apply</button>
      </div>
      <Card>
        {loading ? <Loading /> : rows.length === 0 ? <Empty label="No scored teams yet." /> : (
          <table className="table">
            <thead>
              <tr><th>#</th><th>Team</th><th>Problem</th><th>Track</th><th>Judges</th><th>Avg score</th><th>Status</th></tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.teamId}>
                  <td>{r.rank}</td><td>{r.teamName}</td>
                  <td>{r.problemStatementTitle ?? "—"}</td><td>{r.track ?? "—"}</td>
                  <td>{r.numberOfJudges}</td><td>{r.averageScore?.toFixed(2) ?? "—"}</td>
                  <td>{r.submissionStatus ?? "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Card>
    </>
  );
}
