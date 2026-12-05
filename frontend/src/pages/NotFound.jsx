import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * Generic 404 Not Found page for unknown routes.
 */
export default function NotFound() {
  const { user } = useAuth();

  return (
    <div className="auth-container">
      <div className="auth-card" style={{ textAlign: 'center' }}>
        <div style={{ fontSize: '3.5rem', marginBottom: '0.5rem' }} aria-hidden="true">
          🔍
        </div>
        <h2 style={{ marginBottom: '0.5rem' }}>404 — Page Not Found</h2>
        <p className="auth-subtitle" style={{ marginBottom: '1.5rem' }}>
          The page you are looking for does not exist or may have been moved.
        </p>
        <Link
          to={user ? '/dashboard' : '/login'}
          className="btn-submit"
          style={{ display: 'inline-block', textDecoration: 'none' }}
        >
          {user ? 'Back to Dashboard' : 'Go to Login'}
        </Link>
      </div>
    </div>
  );
}
