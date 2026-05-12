import { useCallback, useEffect, useState } from 'react';
import {
  fetchLogs,
  formatTimestamp,
  sendNotification,
  type NotificationLog,
  type SendNotificationResponse,
} from './api';

const CATEGORIES = ['Sports', 'Finance', 'Movies'] as const;

export default function App() {
  const [category, setCategory] = useState<string>(CATEGORIES[0]);
  const [message, setMessage] = useState('');
  const [messageError, setMessageError] = useState<string | null>(null);
  const [logs, setLogs] = useState<NotificationLog[]>([]);
  const [loadingLogs, setLoadingLogs] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [banner, setBanner] = useState<
    { type: 'success' | 'error'; text: string } | null
  >(null);
  const [lastResult, setLastResult] = useState<SendNotificationResponse | null>(null);

  const loadLogs = useCallback(async () => {
    setLoadingLogs(true);
    try {
      const data = await fetchLogs();
      setLogs(data);
    } catch (e) {
      setBanner({
        type: 'error',
        text: e instanceof Error ? e.message : 'Could not load notification history.',
      });
    } finally {
      setLoadingLogs(false);
    }
  }, []);

  useEffect(() => {
    void loadLogs();
  }, [loadLogs]);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setBanner(null);
    setLastResult(null);

    const trimmed = message.trim();
    if (!trimmed) {
      setMessageError('Message cannot be empty.');
      return;
    }
    setMessageError(null);

    setSubmitting(true);
    try {
      const result = await sendNotification(category, trimmed);
      setLastResult(result);
      setBanner({
        type: 'success',
        text: `Sent to ${result.recipientCount} subscriber(s), ${result.dispatchCount} channel dispatch(es).`,
      });
      await loadLogs();
    } catch (err) {
      setBanner({
        type: 'error',
        text: err instanceof Error ? err.message : 'Send failed.',
      });
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <h1>Notification center</h1>
      <p className="subtitle">
        Submit a category and message. Subscribers get notified on their preferred channels (mock
        send; entries are logged).
      </p>

      <section className="panel">
        <h2>Send notification</h2>
        {banner ? (
          <div className={`banner ${banner.type}`} role="status">
            {banner.text}
          </div>
        ) : null}
        <form onSubmit={onSubmit}>
          <div className="field">
            <label htmlFor="category">Category</label>
            <select
              id="category"
              value={category}
              onChange={(ev) => setCategory(ev.target.value)}
            >
              {CATEGORIES.map((c) => (
                <option key={c} value={c}>
                  {c}
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label htmlFor="message">Message</label>
            <textarea
              id="message"
              value={message}
              onChange={(ev) => {
                setMessage(ev.target.value);
                if (messageError) setMessageError(null);
              }}
              placeholder="Write the notification body…"
              aria-invalid={messageError ? true : undefined}
              aria-describedby={messageError ? 'message-error' : undefined}
            />
            {messageError ? (
              <p id="message-error" className="error-text">
                {messageError}
              </p>
            ) : null}
          </div>
          <button type="submit" disabled={submitting}>
            {submitting ? 'Sending…' : 'Send'}
          </button>
        </form>

        {lastResult ? (
          <div style={{ marginTop: '1.25rem' }}>
            <h3 style={{ fontSize: '0.95rem', margin: '0 0 0.5rem' }}>Last dispatch</h3>
            <ul className="log-list">
              {lastResult.attempts.map((a, i) => (
                <li key={`${a.userId}-${a.channelCode}-${i}`} className="log-item">
                  <header>
                    <span className="badge">{a.channelDisplayName}</span>
                    <span className="meta">
                      {a.userName} · {a.success ? 'delivered' : 'failed'}
                    </span>
                  </header>
                  {!a.success && a.errorDetail ? (
                    <p className="error-text" style={{ margin: 0 }}>
                      {a.errorDetail}
                    </p>
                  ) : null}
                </li>
              ))}
            </ul>
          </div>
        ) : null}
      </section>

      <section className="panel">
        <h2>Notification log (newest first)</h2>
        {loadingLogs ? (
          <p className="empty">Loading history…</p>
        ) : logs.length === 0 ? (
          <p className="empty">No notifications sent yet.</p>
        ) : (
          <ul className="log-list">
            {logs.map((log) => (
              <li key={log.id} className="log-item">
                <header>
                  <span className={`badge ${log.success ? '' : 'fail'}`}>
                    {log.success ? log.channelDisplayName : `${log.channelDisplayName} · failed`}
                  </span>
                  <span className="meta">{formatTimestamp(log.createdAt)}</span>
                </header>
                <p className="meta" style={{ margin: '0 0 0.35rem' }}>
                  {log.categoryName} · {log.userName} &lt;{log.userEmail}&gt;
                </p>
                <p className="message-preview">{log.messageBody}</p>
                {!log.success && log.errorDetail ? (
                  <p className="error-text" style={{ margin: '0.5rem 0 0' }}>
                    {log.errorDetail}
                  </p>
                ) : null}
              </li>
            ))}
          </ul>
        )}
      </section>
    </>
  );
}
