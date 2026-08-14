import { useState, type FormEvent } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { Alert, errorMessage } from "../components/ui";
import heroArt from "../assets/hackathon-team.svg";

export default function LoginPage() {
  const { login, user } = useAuth();
  const navigate = useNavigate();
  const location = useLocation() as { state?: { from?: string } };
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to={location.state?.from ?? "/"} replace />;

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setBusy(true); setError("");
    try {
      await login({ email, password });
      navigate(location.state?.from ?? "/", { replace: true });
    } catch (err) { setError(errorMessage(err)); }
    finally { setBusy(false); }
  }

  return (
    <div className="auth-wrap auth-dark">
      <div className="auth-art"><img src={heroArt} alt="Hackathon team" /><span>BUILD • COLLABORATE • WIN</span></div>
      <form className="card auth-card" onSubmit={onSubmit}>
        <div className="auth-brand">
          <div className="brand-mark">BB</div>
          <h1>ByteBattalion</h1>
          <p className="muted">Hackathon command center</p>
        </div>
        <Alert>{error}</Alert>
        <label>Email
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoComplete="email" placeholder="you@example.com" />
        </label>
        <label>Password
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={6} autoComplete="current-password" placeholder="••••••••" />
        </label>
        <button className="btn" disabled={busy}>{busy ? "Signing you in…" : "Sign in →"}</button>
        <p className="muted small" style={{textAlign:"center", marginBottom:0}}>
          New to the hackathon? <Link to="/register">Create your account</Link>
        </p>
      </form>
    </div>
  );
}
