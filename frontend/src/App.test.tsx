import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import App from './App';
import {
  fetchLogs,
  sendNotification,
  type NotificationLog,
  type SendNotificationResponse,
} from './api';

vi.mock('./api', async () => {
  const actual = await vi.importActual<typeof import('./api')>('./api');

  return {
    ...actual,
    fetchLogs: vi.fn(),
    formatTimestamp: vi.fn((iso: string) => `formatted ${iso}`),
    sendNotification: vi.fn(),
  };
});

const mockFetchLogs = vi.mocked(fetchLogs);
const mockSendNotification = vi.mocked(sendNotification);

function buildLog(overrides: Partial<NotificationLog> = {}): NotificationLog {
  return {
    id: 1,
    categoryName: 'Sports',
    channelCode: 'EMAIL',
    channelDisplayName: 'E-Mail',
    userId: 10,
    userName: 'Alice Johnson',
    userEmail: 'alice@example.com',
    messageBody: 'Existing notification',
    success: true,
    errorDetail: null,
    createdAt: '2026-05-11T21:00:00Z',
    ...overrides,
  };
}

function buildSendResponse(
  overrides: Partial<SendNotificationResponse> = {}
): SendNotificationResponse {
  return {
    category: 'Finance',
    recipientCount: 1,
    dispatchCount: 1,
    attempts: [
      {
        userId: 10,
        userName: 'Alice Johnson',
        channelCode: 'EMAIL',
        channelDisplayName: 'E-Mail',
        success: true,
        errorDetail: null,
      },
    ],
    ...overrides,
  };
}

describe('App', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockFetchLogs.mockResolvedValue([]);
  });

  it('loads and renders existing notification logs', async () => {
    mockFetchLogs.mockResolvedValueOnce([buildLog()]);

    render(<App />);

    expect(screen.getByText('Loading history…')).toBeInTheDocument();
    expect(await screen.findByText('Existing notification')).toBeInTheDocument();
    expect(screen.getByText(/Sports.*Alice Johnson/)).toBeInTheDocument();
    expect(screen.getByText('formatted 2026-05-11T21:00:00Z')).toBeInTheDocument();
  });

  it('validates that the message is not empty before submitting', async () => {
    const user = userEvent.setup();

    render(<App />);

    await screen.findByText('No notifications sent yet.');
    await user.click(screen.getByRole('button', { name: 'Send' }));

    expect(screen.getByText('Message cannot be empty.')).toBeInTheDocument();
    expect(mockSendNotification).not.toHaveBeenCalled();
  });

  it('submits the selected category and refreshes logs after success', async () => {
    const user = userEvent.setup();
    mockFetchLogs
      .mockResolvedValueOnce([])
      .mockResolvedValueOnce([
        buildLog({
          id: 2,
          categoryName: 'Finance',
          messageBody: 'Market update',
        }),
      ]);
    mockSendNotification.mockResolvedValueOnce(buildSendResponse());

    render(<App />);

    await screen.findByText('No notifications sent yet.');
    await user.selectOptions(screen.getByLabelText('Category'), 'Finance');
    await user.type(screen.getByLabelText('Message'), '  Market update  ');
    await user.click(screen.getByRole('button', { name: 'Send' }));

    await waitFor(() => {
      expect(mockSendNotification).toHaveBeenCalledWith('Finance', 'Market update');
    });
    expect(
      await screen.findByText('Sent to 1 subscriber(s), 1 channel dispatch(es).')
    ).toBeInTheDocument();
    expect(screen.getByText('Last dispatch')).toBeInTheDocument();
    expect(screen.getByText(/Alice Johnson.*delivered/)).toBeInTheDocument();

    const history = screen.getByRole('heading', {
      name: 'Notification log (newest first)',
    }).parentElement;
    expect(history).not.toBeNull();
    expect(within(history!).getByText('Market update')).toBeInTheDocument();
  });

  it('shows an error banner when sending fails', async () => {
    const user = userEvent.setup();
    mockSendNotification.mockRejectedValueOnce(new Error('Unknown category'));

    render(<App />);

    await screen.findByText('No notifications sent yet.');
    await user.type(screen.getByLabelText('Message'), 'Breaking news');
    await user.click(screen.getByRole('button', { name: 'Send' }));

    expect(await screen.findByRole('status')).toHaveTextContent('Unknown category');
  });
});
