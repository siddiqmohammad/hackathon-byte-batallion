import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import { notificationsApi } from "../api/services";
import type { Role } from "../types";

const NAV: { to: string; label: string; icon: string; roles?: Role[] }[] = [
  { to: "/", label: "Overview", icon: "⌂" },
  { to: "/problems", label: "Problems", icon: "◆" },
  { to: "/teams", label: "Teams", icon: "◈" },
  { to: "/submission", label: "Submission", icon: "↗", roles: ["PARTICIPANT", "TEAM_LEAD", "ADMIN"] },
  { to: "/judging", label: "Judging", icon: "★", roles: ["JUDGE", "ADMIN"] },
  { to: "/leaderboard", label: "Leaderboard", icon: "♛" },
  { to: "/events", label: "Events", icon: "◷" },
  { to: "/notifications", label: "Inbox", icon: "●" },
  { to: "/admin", label: "Admin", icon: "⚙", roles: ["ADMIN"] },
];

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);

  useEffect(() => {
    if (!user) return;
    let alive = true;
    const load = () => notificationsApi.unreadCount()
      .then((n) => alive && setUnread(Number(n) || 0))
      .catch(() => undefined);
    void load();
    const id = window.setInterval(load, 60000);
    return () => { alive = false; window.clearInterval(id); };
  }, [user]);

  return (
    <div className="shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">BB</span>
          <div><strong>ByteBattalion</strong><div className="muted small">Hackathon Portal</div></div>
        </div>
        <nav>
          {NAV.filter((i) => !i.roles || (user && i.roles.includes(user.role))).map((item) => (
            <NavLink key={item.to} to={item.to} end={item.to === "/"}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}>
              <span><span style={{opacity:.7, marginRight:".55rem"}}>{item.icon}</span>{item.label}</span>
              {item.to === "/notifications" && unread > 0 && <span className="pill">{unread}</span>}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-foot">
          <div className="small"><strong>{user?.name}</strong><div className="muted">{user?.role}</div></div>
          <button className="btn ghost" onClick={() => { logout(); navigate("/login"); }}>Sign out</button>
        </div>
      </aside>
      <main className="content"><Outlet /></main>
    </div>
  );
}
