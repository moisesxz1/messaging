import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { fetchLogs, formatTimestamp, sendNotification } from './api';

const fetchMock = vi.fn();

describe('api helpers', () => {
  beforeEach(() => {
    fetchMock.mockReset();
    vi.stubGlobal('fetch', fetchMock);
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('sendNotification posts category and message and returns the response body', async () => {
    const body = {
      category: 'Sports',
      recipientCount: 2,
      dispatchCount: 5,
      attempts: [],
    };
    fetchMock.mockResolvedValueOnce({
      ok: true,
      json: async () => body,
    });

    await expect(sendNotification('Sports', 'Game started')).resolves.toEqual(body);
    expect(fetchMock).toHaveBeenCalledWith('/api/notifications/send', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ category: 'Sports', message: 'Game started' }),
    });
  });

  it('sendNotification surfaces backend error messages', async () => {
    fetchMock.mockResolvedValueOnce({
      ok: false,
      status: 404,
      statusText: 'Not Found',
      json: async () => ({ message: 'Unknown category: Weather' }),
    });

    await expect(sendNotification('Weather', 'Rain')).rejects.toThrow(
      'Unknown category: Weather'
    );
  });

  it('fetchLogs loads notification history', async () => {
    const logs = [
      {
        id: 1,
        categoryName: 'Movies',
        channelCode: 'PUSH',
        channelDisplayName: 'Push Notification',
        userId: 3,
        userName: 'Carol Davis',
        userEmail: 'carol@example.com',
        messageBody: 'New trailer',
        success: true,
        errorDetail: null,
        createdAt: '2026-05-11T21:00:00Z',
      },
    ];
    fetchMock.mockResolvedValueOnce({
      ok: true,
      json: async () => logs,
    });

    await expect(fetchLogs()).resolves.toEqual(logs);
    expect(fetchMock).toHaveBeenCalledWith('/api/notifications/logs');
  });

  it('fetchLogs throws when the request fails', async () => {
    fetchMock.mockResolvedValueOnce({
      ok: false,
      status: 500,
    });

    await expect(fetchLogs()).rejects.toThrow('Failed to load logs (500)');
  });

  it('formatTimestamp falls back to the input if date formatting fails', () => {
    const formatterSpy = vi
      .spyOn(Intl, 'DateTimeFormat')
      .mockImplementationOnce(() => {
        throw new Error('formatter unavailable');
      });

    expect(formatTimestamp('bad timestamp')).toBe('bad timestamp');
    formatterSpy.mockRestore();
  });
});
