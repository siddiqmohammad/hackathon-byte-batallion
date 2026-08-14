import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { eventsApi, leaderboardApi, problemsApi, teamsApi } from "../api/services";
import { useAuth } from "../context/AuthContext";
import { Card, Empty, Loading, PageHeader, errorMessage, Alert } from "../components/ui";
import type { EventResponse, LeaderboardEntryResponse, TeamResponse } from "../types";
import heroArt from "../assets/hackathon-hero.svg";
import teamArt from "../assets/hackathon-team.svg";
import trophyArt from "../assets/trophy.svg";

export default function OverviewPage() {
  const { user } = useAuth();
  const [problems, setProblems] = useState(0);
  const [teams, setTeams] = useState<TeamResponse[]>([]);
  const [events, setEvents] = useState<EventResponse[]>([]);
  const [top, setTop] = useState<LeaderboardEntryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.allSettled([
      problemsApi.list(),
      teamsApi.list(),
      eventsApi.list(),
      leaderboardApi.list({ sort: "desc" }),
    ])
      .then(([p, t, e, l]) => {
        if (p.status === "fulfilled") setProblems(p.value?.length ?? 0);
        if (t.status === "fulfilled") setTeams(t.value ?? []);
        if (e.status === "fulfilled") setEvents(e.value ?? []);
        if (l.status === "fulfilled") setTop((l.value ?? []).slice(0, 5));
        const failed = [p, t, e, l].find((r) => r.status === "rejected");
        if (failed && failed.status === "rejected") setError(errorMessage(failed.reason));
      })
      .finally(() => setLoading(false));
  }, []);

  const activeEvent = events.find((e) => e.status === "ACTIVE") ?? events[0];

  if (loading) return <Loading />;

  return (
    <>
      <PageHeader title={`Welcome, ${user?.name ?? "there"}`} subtitle="Your hackathon at a glance." />
      <Alert>{error}</Alert>

      <section className="hero-card">
        <div className="hero-copy">
          <span className="hero-kicker">⚡ HACKATHON MODE ON</span>
          <h2>Build something bold.<br/><span>Ship it. Win it.</span></h2>
          <p>Manage teams, problem statements, submissions, judging and the live leaderboard from one command center.</p>
          <div className="row">
            <Link className="btn" to="/teams">Explore teams</Link>
            <Link className="btn ghost" to="/problems">View challenges</Link>
          </div>
        </div>
        <div className="hero-art"><img src={heroArt} alt="Anime-inspired hackathon team building a project" /></div>
      </section>

      <div className="feature-strip">
        <div><img src={teamArt} alt="Hackathon team"/><div><strong>Team up</strong><span className="muted small">Find builders and collaborate</span></div></div>
        <div><img src={trophyArt} alt="Hackathon trophy"/><div><strong>Compete</strong><span className="muted small">Submit, judge and climb the board</span></div></div>
      </div>

      <div className="grid stats">
        <Card>
          <div className="stat">{problems}</div>
          <div className="muted">Problem statements</div>
        </Card>
        <Card>
          <div className="stat">{teams.length}</div>
          <div className="muted">Registered teams</div>
        </Card>
        <Card>
          <div className="stat">{teams.filter((t) => t.available).length}</div>
          <div className="muted">Teams with open slots</div>
        </Card>
        <Card>
          <div className="stat">{events.length}</div>
          <div className="muted">Events</div>
        </Card>
      </div>

      <div className="grid two">
        <Card>
          <h2>Active event</h2>
          {activeEvent ? (
            <>
              <h3>{activeEvent.name}</h3>
              <p className="muted">{activeEvent.description}</p>
              <p className="small">
                Submission deadline:{" "}
                <strong>{new Date(activeEvent.submissionDeadline).toLocaleString()}</strong>
              </p>
              <Link className="btn ghost" to="/events">
                View all events
              </Link>
            </>
          ) : (
            <Empty label="No events scheduled yet." />
          )}
        </Card>

        <Card>
          <h2>Top teams</h2>
          {top.length === 0 ? (
            <Empty label="Leaderboard is empty until judging starts." />
          ) : (
            <table className="table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Team</th>
                  <th>Avg</th>
                </tr>
              </thead>
              <tbody>
                {top.map((r) => (
                  <tr key={r.teamId}>
                    <td>{r.rank}</td>
                    <td>{r.teamName}</td>
                    <td>{r.averageScore?.toFixed(2) ?? "—"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </Card>
      </div>
    </>
  );
}
