import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { Alert, errorMessage } from "../components/ui";
import type { Role } from "../types";

const ROLES: Role[] = ["PARTICIPANT", "TEAM_LEAD", "JUDGE", "ADMIN"];

export default function RegisterPage() {
  const { register, user } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    collegeOrCompany: "",
    skills: "",
    role: "PARTICIPANT" as Role,
  });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/" replace />;

  const set = (k: keyof typeof form) => (e: { target: { value: string } }) =>
    setForm((f) => ({ ...f, [k]: e.target.value }));

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      await register(form);
      navigate("/", { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-wrap">
      <form className="card auth-card" onSubmit={onSubmit}>
        <h1>Create account</h1>
        <p className="muted">Register as a participant, judge or organizer.</p>
        <Alert>{error}</Alert>
        <label>
          Full name
          <input value={form.name} onChange={set("name")} required />
        </label>
        <label>
          Email
          <input type="email" value={form.email} onChange={set("email")} required />
        </label>
        <label>
          Password
          <input
            type="password"
            value={form.password}
            onChange={set("password")}
            required
            minLength={6}
          />
        </label>
        <label>
          College or company
          <input value={form.collegeOrCompany} onChange={set("collegeOrCompany")} />
        </label>
        <label>
          Skills
          <input
            value={form.skills}
            onChange={set("skills")}
            placeholder="React, Spring Boot, Postgres"
          />
        </label>
        <label>
          Role
          <select value={form.role} onChange={set("role")}>
            {ROLES.map((r) => (
              <option key={r} value={r}>
                {r}
              </option>
            ))}
          </select>
        </label>
        <button className="btn" disabled={busy}>
          {busy ? "Creating…" : "Create account"}
        </button>
        <p className="muted small">
          Already registered? <Link to="/login">Sign in</Link>
        </p>
      </form>
    </div>
  );
}
