import React, { Component, type ErrorInfo, type ReactNode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Link, Route, Routes } from 'react-router-dom';
import { ArrowRight, Compass } from 'lucide-react';
import { AppProvider } from './context';
import Layout from './components/Layout';
import AuthModal from './components/AuthModal';
import { EmptyState, Toast } from './components/ui';
import Discover, { Categories, SavedEvents } from './pages/Discover';
import EventDetail from './pages/EventDetail';
import Checkout from './pages/Checkout';
import Tickets, { TicketDetail } from './pages/Tickets';
import Organizer from './pages/Organizer';
import EventEditor from './pages/EventEditor';
import CheckIn from './pages/CheckIn';
import Reports from './pages/Reports';
import Settings from './pages/Settings';
import './styles.css';
import './contrast.css';

class ErrorBoundary extends Component<{ children: ReactNode },{ failed: boolean }> {
  state = { failed:false };
  static getDerivedStateFromError() { return { failed:true }; }
  componentDidCatch(error: Error,info: ErrorInfo) { console.error('Evently UI error',error,info.componentStack); }
  render() { return this.state.failed ? <div className="fatal-error"><span>✳</span><h1>Let’s give that another try.</h1><p>Something unexpected happened. Your bookings are safe on the server.</p><button className="button primary" onClick={() => window.location.assign('/discover')}>Back to Evently <ArrowRight size={17} /></button></div> : this.props.children; }
}
createRoot(document.getElementById('root')!).render(<React.StrictMode><ErrorBoundary><BrowserRouter><AppProvider><Routes><Route element={<Layout />}><Route index element={<Discover />} /><Route path="discover" element={<Discover />} /><Route path="events/:id" element={<EventDetail />} /><Route path="checkout/:id" element={<Checkout />} /><Route path="tickets" element={<Tickets />} /><Route path="tickets/:id" element={<TicketDetail />} /><Route path="saved" element={<SavedEvents />} /><Route path="categories" element={<Categories />} /><Route path="organizer" element={<Organizer />} /><Route path="organizer/events/new" element={<EventEditor />} /><Route path="organizer/events/:id/edit" element={<EventEditor />} /><Route path="organizer/check-in" element={<CheckIn />} /><Route path="organizer/reports" element={<Reports />} /><Route path="settings" element={<Settings />} /><Route path="*" element={<EmptyState icon={<Compass size={32} />} title="A little off the beaten path." description="This page isn’t here, but your next great experience is." action={<Link className="button primary" to="/discover">Back to discovery <ArrowRight size={16} /></Link>} />} /></Route></Routes><AuthModal /><Toast /></AppProvider></BrowserRouter></ErrorBoundary></React.StrictMode>);
