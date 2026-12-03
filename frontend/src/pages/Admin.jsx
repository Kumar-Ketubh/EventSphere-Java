import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '@/components/Navbar.jsx';
import DateBlock from '@/components/DateBlock.jsx';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Badge } from '@/components/ui/badge';
import { BlurFade } from '@/components/ui/blur-fade';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { TextAnimate } from '@/components/ui/text-animate';
import { createEvent, getDashboard } from '@/services/api.js';
import { formatRange } from '@/utils/dates.js';

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || '{}') || {};
  } catch {
    return {};
  }
}

function defaultWindow() {
  const start = new Date();
  start.setDate(start.getDate() + 1);
  start.setHours(10, 0, 0, 0);
  const end = new Date(start);
  end.setHours(12, 0, 0, 0);
  const toLocalInput = (d) => {
    const pad = (n) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  };
  return { startTime: toLocalInput(start), endTime: toLocalInput(end) };
}

/** Admin panel: add new campus events and see what is currently scheduled. */
export default function Admin() {
  const user = readUser();
  const isAdmin = user.role === 'ADMIN';

  const initialDates = defaultWindow();
  const [form, setForm] = useState({
    title: '',
    venue: '',
    startTime: initialDates.startTime,
    endTime: initialDates.endTime,
    totalSeats: '60',
    description: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [alert, setAlert] = useState(null);
  const [events, setEvents] = useState([]);
  const [loadingEvents, setLoadingEvents] = useState(true);

  const loadEvents = useCallback(async () => {
    try {
      const res = await getDashboard();
      const d = res.data || {};
      setEvents([
        ...(d.live || []).map((e) => ({ ...e, status: 'On now' })),
        ...(d.upcoming || []).map((e) => ({ ...e, status: 'Upcoming' })),
        ...(d.previous || []).map((e) => ({ ...e, status: 'Ended' })),
      ]);
    } catch {
      // Non-blocking: the form can still submit.
    } finally {
      setLoadingEvents(false);
    }
  }, []);

  useEffect(() => {
    if (isAdmin) loadEvents();
    else setLoadingEvents(false);
  }, [isAdmin, loadEvents]);

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setAlert(null);
    setSubmitting(true);
    try {
      const payload = {
        title: form.title.trim(),
        venue: form.venue.trim(),
        startTime: form.startTime,
        endTime: form.endTime,
        totalSeats: Number(form.totalSeats),
        description: form.description.trim(),
      };
      const res = await createEvent(payload);
      setAlert({ type: 'success', message: `Added "${res.data.title}". Students can book it now.` });
      const nextDates = defaultWindow();
      setForm({
        title: '',
        venue: '',
        startTime: nextDates.startTime,
        endTime: nextDates.endTime,
        totalSeats: '60',
        description: '',
      });
      await loadEvents();
    } catch (err) {
      setAlert({
        type: 'error',
        message: err.response?.data?.message || 'Could not add the event. Check the details and try again.',
      });
    } finally {
      setSubmitting(false);
    }
  };

  const isError = alert?.type === 'error';

  return (
    <div className="min-h-dvh">
      <Navbar />
      <main className="mx-auto max-w-4xl px-5 pt-12 pb-20 sm:px-8">
        <h1 className="font-display text-6xl leading-none tracking-tight text-mist sm:text-7xl">
          <TextAnimate as="span" by="word" animation="blurInUp" once startOnView={false} className="font-extralight">
            Admin
          </TextAnimate>
        </h1>
        <BlurFade delay={0.2}>
          <p className="mt-4 max-w-xl text-ash">
            Add new campus events. They appear on the dashboard and landing page straight away.
          </p>
        </BlurFade>

        {!isAdmin ? (
          <Alert role="alert" className="mt-8 border-clay/50 bg-clay/10">
            <AlertDescription className="text-mist">
              Admin access required. Log in with an admin account to add events.{' '}
              <Link to="/dashboard" className="font-semibold text-sand underline underline-offset-4">
                Back to events
              </Link>
            </AlertDescription>
          </Alert>
        ) : (
          <>
            {alert && (
              <BlurFade>
                <Alert
                  role={isError ? 'alert' : 'status'}
                  className={
                    isError
                      ? 'mt-8 flex items-center justify-between gap-4 border-clay/50 bg-clay/10'
                      : 'mt-8 flex items-center justify-between gap-4 border-sand/40 bg-sand/10'
                  }
                >
                  <AlertDescription className="text-mist">
                    {alert.message}{' '}
                    {!isError && (
                      <Link to="/dashboard" className="ml-1 font-semibold text-sand underline underline-offset-4">
                        View on dashboard
                      </Link>
                    )}
                  </AlertDescription>
                  <Button variant="ghost" size="sm" onClick={() => setAlert(null)} className="text-mist hover:bg-raised">
                    Dismiss
                  </Button>
                </Alert>
              </BlurFade>
            )}

            <BlurFade delay={0.15}>
              <Card className="mt-10 px-6 py-6">
                <h2 className="font-display text-2xl font-extrabold text-mist">Add an event</h2>
                <form onSubmit={handleSubmit} className="mt-5 grid gap-5 sm:grid-cols-2">
                  <div className="space-y-2 sm:col-span-2">
                    <Label htmlFor="event-title">Event title</Label>
                    <Input
                      id="event-title"
                      name="title"
                      maxLength={255}
                      type="text"
                      placeholder="Design Systems Workshop"
                      className="h-11 bg-surface text-mist"
                      value={form.title}
                      onChange={handleChange}
                      required
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="event-venue">Venue</Label>
                    <Input
                      id="event-venue"
                      name="venue"
                      maxLength={255}
                      type="text"
                      placeholder="Auditorium B"
                      className="h-11 bg-surface text-mist"
                      value={form.venue}
                      onChange={handleChange}
                      required
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="event-seats">Total seats</Label>
                    <Input
                      id="event-seats"
                      name="totalSeats"
                      type="number"
                      min="1"
                      className="h-11 bg-surface text-mist tabular-nums"
                      value={form.totalSeats}
                      onChange={handleChange}
                      required
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="event-start">Start time</Label>
                    <Input
                      id="event-start"
                      name="startTime"
                      type="datetime-local"
                      className="h-11 bg-surface text-mist tabular-nums"
                      value={form.startTime}
                      onChange={handleChange}
                      required
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="event-end">End time</Label>
                    <Input
                      id="event-end"
                      name="endTime"
                      type="datetime-local"
                      className="h-11 bg-surface text-mist tabular-nums"
                      value={form.endTime}
                      onChange={handleChange}
                      required
                    />
                  </div>

                  <div className="space-y-2 sm:col-span-2">
                    <Label htmlFor="event-description">Description</Label>
                    <textarea
                      id="event-description"
                      name="description"
                      rows={3}
                      maxLength={1000}
                      placeholder="What students can expect from this session."
                      className="w-full rounded-md border border-input bg-surface px-3 py-2 text-sm text-mist placeholder:text-muted-foreground focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/50 focus-visible:outline-none"
                      value={form.description}
                      onChange={handleChange}
                    />
                  </div>

                  <div className="sm:col-span-2">
                    <Button type="submit" variant="accent" size="xl" disabled={submitting}>
                      {submitting ? 'Adding event...' : 'Add event'}
                    </Button>
                  </div>
                </form>
              </Card>
            </BlurFade>

            <section aria-labelledby="scheduled-heading" className="mt-14">
              <h2 id="scheduled-heading" className="font-display text-3xl font-extrabold text-mist">
                Scheduled events <span className="font-extralight text-ash">({events.length})</span>
              </h2>
              {loadingEvents ? (
                <p className="mt-4 text-ash" role="status">
                  Loading events...
                </p>
              ) : events.length === 0 ? (
                <p className="mt-4 text-ash">No events scheduled yet.</p>
              ) : (
                <ul className="mt-5 grid gap-4">
                  {events.map((ev) => (
                    <li key={ev.id}>
                      <Card className="flex-row items-start gap-4 px-5 py-4">
                        <DateBlock iso={ev.startTime} muted={ev.status === 'Ended'} />
                        <div className="min-w-0 flex-1">
                          <div className="flex flex-wrap items-center gap-2">
                            <h3 className="font-display text-xl font-extrabold text-mist">{ev.title}</h3>
                            <Badge
                              variant={ev.status === 'Ended' ? 'outline' : 'default'}
                              className={
                                ev.status === 'On now'
                                  ? 'border-clay/40 bg-clay/15 text-clay'
                                  : ev.status === 'Upcoming'
                                    ? 'border-sand/40 bg-sand/15 text-sand'
                                    : 'border-line text-ash'
                              }
                            >
                              {ev.status}
                            </Badge>
                          </div>
                          <p className="text-sm font-semibold text-mist/90">{ev.venue}</p>
                          <p className="text-xs text-ash tabular-nums">{formatRange(ev.startTime, ev.endTime)}</p>
                          <p className="mt-1 text-sm text-ash tabular-nums">
                            {ev.bookedSeats} / {ev.totalSeats} seats booked
                          </p>
                        </div>
                      </Card>
                    </li>
                  ))}
                </ul>
              )}
            </section>
          </>
        )}
      </main>
    </div>
  );
}
