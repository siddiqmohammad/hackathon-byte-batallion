import { useEffect, useState } from "react";
import { notificationsApi } from "../api/services";
import { Alert, Card, Empty, Loading, PageHeader, errorMessage } from "../components/ui";
import type { NotificationResponse } from "../types";

export default function NotificationsPage() {
  const [items, setItems] = useState<NotificationResponse[]>([]);
  const [unreadOnly, setUnreadOnly] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = () => {
    setLoading(true);
    notificationsApi.list({ unreadOnly, limit: 50 })
      .then((d) => setItems(d ?? []))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  };
  useEffect(load, [unreadOnly]);

  return (
    <>
      <PageHeader title="Inbox" subtitle="Deadline reminders, judging updates and team activity." />
      <Alert>{error}</Alert>
      <div className="toolbar">
        <label className="check">
          <input type="checkbox" checked={unreadOnly} onChange={(e) => setUnreadOnly(e.target.checked)} />
          Unread only
        </label>
        <button className="btn ghost" onClick={() => notificationsApi.markAllRead().then(load).catch((e) => setError(errorMessage(e)))}>
          Mark all read
        </button>
      </div>
      {loading ? <Loading /> : items.length === 0 ? <Empty label="Nothing here yet." /> : (
        <div className="grid">
          {items.map((n) => (
            <Card key={n.id} className={n.read ? "" : "unread"}>
              <div className="row between">
                <strong>{n.title}</strong>
                <span className="muted small">{new Date(n.createdAt).toLocaleString()}</span>
              </div>
              <p className="muted">{n.message}</p>
              {!n.read && (
                <button className="btn ghost" onClick={() => notificationsApi.markRead(n.id).then(load).catch((e) => setError(errorMessage(e)))}>
                  Mark as read
                </button>
              )}
            </Card>
          ))}
        </div>
      )}
    </>
  );
}
