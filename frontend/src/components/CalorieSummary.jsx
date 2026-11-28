import React from 'react';

/**
 * Summary banner displaying total calories consumed vs daily target,
 * with a progress bar and warning banner when exceeded.
 */
export default function CalorieSummary({ summary, selectedDate, onDateChange }) {
  const totalCalories = summary?.totalCalories || 0;
  const target = summary?.dailyTarget;
  const isExceeded = summary?.isExceeded || (target && totalCalories > target);
  const excess = isExceeded ? totalCalories - target : 0;
  const remaining = target && !isExceeded ? target - totalCalories : 0;

  // Percentage for progress bar (capped at 100 for bar width, but excess flagged)
  const percentage = target ? Math.min(Math.round((totalCalories / target) * 100), 100) : 0;

  const handlePrevDay = () => {
    const d = new Date(selectedDate);
    d.setDate(d.getDate() - 1);
    onDateChange(d.toISOString().split('T')[0]);
  };

  const handleNextDay = () => {
    const d = new Date(selectedDate);
    d.setDate(d.getDate() + 1);
    onDateChange(d.toISOString().split('T')[0]);
  };

  const handleToday = () => {
    onDateChange(new Date().toISOString().split('T')[0]);
  };

  const isToday = selectedDate === new Date().toISOString().split('T')[0];

  return (
    <div className="calorie-summary-card">
      {/* Date Navigation Bar */}
      <div className="date-nav-row">
        <div className="date-controls">
          <button type="button" onClick={handlePrevDay} className="btn-date-nav" title="Previous Day">
            &larr;
          </button>
          <input
            type="date"
            value={selectedDate}
            onChange={(e) => onDateChange(e.target.value)}
            className="date-picker-input"
          />
          <button type="button" onClick={handleNextDay} className="btn-date-nav" title="Next Day">
            &rarr;
          </button>
          {!isToday && (
            <button type="button" onClick={handleToday} className="btn-today-pill">
              Today
            </button>
          )}
        </div>
      </div>

      {/* Target Exceeded RED Warning Banner */}
      {isExceeded && (
        <div className="alert alert-exceeded" role="alert">
          <span className="exceeded-icon">⚠️</span>
          <div>
            <strong>Calorie Target Exceeded!</strong>
            <p>You have exceeded your daily target by <strong>{excess.toLocaleString()} kcal</strong>.</p>
          </div>
        </div>
      )}

      {/* Calorie Progress & Big Numbers */}
      <div className="summary-metrics">
        <div className="metric-box">
          <span className="metric-title">Consumed</span>
          <span className="metric-value">{totalCalories.toLocaleString()} <small>kcal</small></span>
        </div>

        <div className="metric-divider">/</div>

        <div className="metric-box">
          <span className="metric-title">Daily Goal</span>
          <span className="metric-value">
            {target ? `${target.toLocaleString()}` : '—'} <small>kcal</small>
          </span>
        </div>

        <div className="metric-box metric-remaining">
          <span className="metric-title">{isExceeded ? 'Over by' : 'Remaining'}</span>
          <span className={`metric-value ${isExceeded ? 'text-danger' : 'text-success'}`}>
            {isExceeded ? `+${excess.toLocaleString()}` : (target ? remaining.toLocaleString() : '—')}{' '}
            <small>kcal</small>
          </span>
        </div>
      </div>

      {/* Progress Bar */}
      {target && (
        <div className="progress-container">
          <div
            className={`progress-fill ${isExceeded ? 'progress-fill-exceeded' : ''}`}
            style={{ width: `${percentage}%` }}
          />
        </div>
      )}
    </div>
  );
}
