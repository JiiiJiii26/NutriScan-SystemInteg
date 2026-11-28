import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import TargetForm from '../components/TargetForm';
import CalorieSummary from '../components/CalorieSummary';
import FoodSearch from '../components/FoodSearch';
import MealList from '../components/MealList';
import {
  getCalorieTarget,
  getMealsByDate,
  getMealSummaryByDate,
} from '../api';

/**
 * Dashboard (Increment 3)
 *
 * Shows:
 *  - Calorie Target (set / update)
 *  - Calorie Summary for the selected date (with exceeded warning)
 *  - Food Search (barcode or name) with "Add to Diary" action
 *  - Meal List grouped by type (Breakfast / Lunch / Dinner / Snack)
 *
 * All data is re-fetched whenever the selected date changes or a meal
 * is logged / deleted.
 */
export default function Dashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  // ── State ──────────────────────────────────────────────────────────
  // today's date in YYYY-MM-DD format, used as the default selected date
  const todayStr = () => new Date().toISOString().split('T')[0];

  const [selectedDate, setSelectedDate] = useState(todayStr());
  const [target, setTarget]       = useState(null);   // { id, dailyCalories, updatedAt }
  const [meals, setMeals]         = useState([]);      // array of MealEntryResponse
  const [summary, setSummary]     = useState(null);    // MealSummaryResponse
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState('');

  // ── Redirect if not authenticated ─────────────────────────────────
  useEffect(() => {
    if (!user) {
      navigate('/login');
    }
  }, [user, navigate]);

  // ── Data fetching ──────────────────────────────────────────────────
  /**
   * Fetch calorie target (once on mount — target is not date-specific).
   */
  const fetchTarget = useCallback(async () => {
    try {
      const data = await getCalorieTarget();
      setTarget(data); // null if no target set yet
    } catch {
      // 404 means no target set yet — treat as null
      setTarget(null);
    }
  }, []);

  /**
   * Fetch meals and summary for a given date.
   */
  const fetchMealsAndSummary = useCallback(async (date) => {
    try {
      const [mealsData, summaryData] = await Promise.all([
        getMealsByDate(date),
        getMealSummaryByDate(date),
      ]);
      setMeals(mealsData || []);
      setSummary(summaryData || null);
    } catch (err) {
      setError('Failed to load meal data. Please refresh.');
      setMeals([]);
      setSummary(null);
    }
  }, []);

  // Initial load
  useEffect(() => {
    if (!user) return;
    setLoading(true);
    setError('');
    Promise.all([fetchTarget(), fetchMealsAndSummary(selectedDate)]).finally(() =>
      setLoading(false)
    );
  }, [user]); // only run on mount / user change

  // Re-fetch meals + summary whenever the date changes (not on first mount,
  // which is handled above)
  const isFirstRender = React.useRef(true);
  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false;
      return;
    }
    fetchMealsAndSummary(selectedDate);
  }, [selectedDate, fetchMealsAndSummary]);

  // ── Event handlers ─────────────────────────────────────────────────
  /** Called when TargetForm saves a new/updated target. */
  const handleTargetUpdated = (updatedTarget) => {
    setTarget(updatedTarget);
    // Refresh summary so the target value shown there is also updated
    fetchMealsAndSummary(selectedDate);
  };

  /** Called when CalorieSummary date navigation changes the date. */
  const handleDateChange = (newDate) => {
    setSelectedDate(newDate);
  };

  /** Called after FoodSearch logs a meal ("Add to Diary"). */
  const handleMealLogged = () => {
    fetchMealsAndSummary(selectedDate);
  };

  /** Called after MealList deletes or manually adds a meal. */
  const handleMealChanged = () => {
    fetchMealsAndSummary(selectedDate);
  };

  // ── Render ─────────────────────────────────────────────────────────
  if (!user) return null;

  return (
    <div className="dashboard-container">

      {/* ── Welcome Banner (kept from Increment 1) ─────────────────── */}
      <section className="welcome-banner">
        <div className="welcome-text">
          <div className="badge-row">
            <span className="role-pill">ROLE: {user.role}</span>
            <span className={`provider-pill provider-${user.provider?.toLowerCase()}`}>
              {user.provider === 'GOOGLE' ? 'Google Account' : 'Local Account'}
            </span>
          </div>
          <h1 className="welcome-title">
            Mabuhay, <span className="highlight-name">{user.fullName}</span>! 👋
          </h1>
          <p className="welcome-subtitle">
            Track your daily nutrition below.
          </p>
        </div>
      </section>

      {/* ── Global error banner ────────────────────────────────────── */}
      {error && (
        <div className="alert-exceeded" style={{ maxWidth: 900, margin: '0 auto 1rem' }}>
          ⚠️ {error}
        </div>
      )}

      {/* ── Loading skeleton ──────────────────────────────────────── */}
      {loading ? (
        <div style={{ textAlign: 'center', padding: '3rem', color: '#6b7280' }}>
          Loading your dashboard…
        </div>
      ) : (
        <div className="increment3-layout">

          {/* 1. Daily Calorie Target — set / update */}
          <TargetForm
            target={target}
            onTargetUpdated={handleTargetUpdated}
          />

          {/* 2. Calorie Summary — date navigation + totals + exceeded warning */}
          <CalorieSummary
            summary={summary}
            selectedDate={selectedDate}
            onDateChange={handleDateChange}
          />

          {/* 3. Food Search — barcode / name → "Add to Diary" */}
          <FoodSearch
            selectedDate={selectedDate}
            onMealLogged={handleMealLogged}
          />

          {/* 4. Meal List — grouped by Breakfast / Lunch / Dinner / Snack */}
          <MealList
            meals={meals}
            selectedDate={selectedDate}
            onMealChanged={handleMealChanged}
          />

        </div>
      )}
    </div>
  );
}
