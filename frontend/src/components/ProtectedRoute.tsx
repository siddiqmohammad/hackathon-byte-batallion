import type { ReactNode } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import type { Role } from "../types";

export default function ProtectedRoute({
  children,
  roles,
}: {
  children: ReactNode;
  roles?: Role[];
}) {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) return <div className="page-center">Checking your session…</div>;
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  if (roles && !roles.includes(user.role)) {
    return (
      <div className="page-center">
        <div className="card">
          <h2>Not allowed</h2>
          <p className="muted">
            This area needs one of: {roles.join(", ")}. You are signed in as {user.role}.
          </p>
        </div>
      </div>
    );
  }
  return <>{children}</>;
}
