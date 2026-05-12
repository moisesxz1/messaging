const JSON_HEADERS = { 'Content-Type': 'application/json' };

export type SendNotificationResponse = {
  category: string;
  recipientCount: number;
  dispatchCount: number;
  attempts: {
    userId: number;
    userName: string;
    channelCode: string;
    channelDisplayName: string;
    success: boolean;
    errorDetail: string | null;
  }[];
};

export type NotificationLog = {
  id: number;
  categoryName: string;
  channelCode: string;
  channelDisplayName: string;
  userId: number;
  userName: string;
  userEmail: string;
  messageBody: string;
  success: boolean;
  errorDetail: string | null;
  createdAt: string;
};

export async function sendNotification(
  category: string,
  message: string
): Promise<SendNotificationResponse> {
  const res = await fetch('/api/notifications/send', {
    method: 'POST',
    headers: JSON_HEADERS,
    body: JSON.stringify({ category, message }),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    const msg =
      typeof err === 'object' && err && 'message' in err
        ? String((err as { message: string }).message)
        : res.statusText;
    throw new Error(msg || `Request failed (${res.status})`);
  }
  return res.json() as Promise<SendNotificationResponse>;
}

export async function fetchLogs(): Promise<NotificationLog[]> {
  const res = await fetch('/api/notifications/logs');
  if (!res.ok) {
    throw new Error(`Failed to load logs (${res.status})`);
  }
  return res.json() as Promise<NotificationLog[]>;
}

export function formatTimestamp(iso: string): string {
  try {
    return new Intl.DateTimeFormat(undefined, {
      dateStyle: 'medium',
      timeStyle: 'medium',
    }).format(new Date(iso));
  } catch {
    return iso;
  }
}
