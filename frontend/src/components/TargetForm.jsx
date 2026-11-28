import React, { useState, useEffect } from 'react';
import { updateCalorieTarget } from '../api';

/**
 * Component for setting and displaying the student's daily calorie target.
 */
export default function TargetForm({ target, onTargetUpdated }) {
  const [dailyCalories, setDailyCalories] = useState('');
  const [isEditing, setIsEditing] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (target?.dailyCalories) {
      setDailyCalories(target.dailyCalories);
    }
  }, [target]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    const val = Number(dailyCalories);
    if (!val || val < 500 || val > 10000) {
      setError('Daily target must be between 500 and 10,000 kcal.');
      return;
    }

    setSaving(true);
    try {
      const updated = await updateCalorieTarget(val);
      setSuccess('Daily calorie target updated successfully!');
      setIsEditing(false);
      if (onTargetUpdated) {
        onTargetUpdated(updated);
      }
    } catch (err) {
      setError(err.message || 'Failed to update target.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="target-card">
      <div className="target-header">
        <div>
          <span className="target-label">Daily Calorie Target</span>
          <div className="target-display">
            {target?.dailyCalories ? (
              <h3>{target.dailyCalories.toLocaleString()} <span className="target-unit">kcal / day</span></h3>
            ) : (
              <span className="no-target-text">No target set yet</span>
            )}
          </div>
        </div>
        <button
          type="button"
          onClick={() => {
            setIsEditing(!isEditing);
            setError('');
            setSuccess('');
          }}
          className="btn-edit-target"
        >
          {isEditing ? 'Cancel' : (target?.dailyCalories ? 'Change Target' : 'Set Target')}
        </button>
      </div>

      {success && <div className="alert alert-success mt-2">{success}</div>}
      {error && <div className="alert alert-danger mt-2">{error}</div>}

      {isEditing && (
        <form onSubmit={handleSubmit} className="target-form-row mt-3">
          <div className="form-group mb-0 flex-1">
            <input
              type="number"
              min="500"
              max="10000"
              value={dailyCalories}
              onChange={(e) => setDailyCalories(e.target.value)}
              placeholder="e.g. 2000"
              required
              disabled={saving}
              className="target-input"
            />
          </div>
          <button type="submit" className="btn-primary" disabled={saving}>
            {saving ? 'Saving...' : 'Save Target'}
          </button>
        </form>
      )}
    </div>
  );
}
