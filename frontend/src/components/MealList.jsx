import React, { useState } from 'react';
import { removeMeal, logNewMeal } from '../api';

/**
 * Component showing logged meals grouped into 4 categories:
 * Breakfast, Lunch, Dinner, and Snack.
 * Includes deletion and quick manual meal logging.
 */
export default function MealList({ meals = [], selectedDate, onMealChanged }) {
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState('');

  // Quick manual meal add form state
  const [showQuickAdd, setShowQuickAdd] = useState(false);
  const [manualType, setManualType] = useState('LUNCH');
  const [productName, setProductName] = useState('');
  const [servings, setServings] = useState('1');
  const [caloriesPerServing, setCaloriesPerServing] = useState('');
  const [adding, setAdding] = useState(false);

  const handleDelete = async (meal) => {
    const label = meal?.productName ? `"${meal.productName}"` : 'this meal entry';
    if (!window.confirm(`Are you sure you want to delete ${label}? This action cannot be undone.`)) return;
    setError('');
    setDeletingId(meal.id);
    try {
      await removeMeal(meal.id);
      if (onMealChanged) {
        onMealChanged();
      }
    } catch (err) {
      setError(err.message || 'Failed to delete meal entry.');
    } finally {
      setDeletingId(null);
    }
  };

  const handleManualAdd = async (e) => {
    e.preventDefault();
    setError('');

    const numServings = Number(servings);
    const numCal = Number(caloriesPerServing);

    if (!productName.trim()) {
      setError('Food name is required.');
      return;
    }
    if (!numServings || numServings <= 0) {
      setError('Servings must be greater than zero.');
      return;
    }
    if (isNaN(numCal) || numCal < 0) {
      setError('Calories per serving must be 0 or greater.');
      return;
    }

    setAdding(true);
    try {
      await logNewMeal({
        entryDate: selectedDate,
        mealType: manualType,
        productName: productName.trim(),
        barcode: null,
        servings: numServings,
        caloriesPerServing: numCal,
      });

      setProductName('');
      setCaloriesPerServing('');
      setServings('1');
      setShowQuickAdd(false);
      if (onMealChanged) {
        onMealChanged();
      }
    } catch (err) {
      setError(err.message || 'Failed to log manual entry.');
    } finally {
      setAdding(false);
    }
  };

  // Group meals by category
  const categories = [
    { key: 'BREAKFAST', title: '🍳 Breakfast' },
    { key: 'LUNCH', title: '🍛 Lunch' },
    { key: 'DINNER', title: '🍲 Dinner' },
    { key: 'SNACK', title: '🍪 Snack' },
  ];

  const grouped = {
    BREAKFAST: meals.filter((m) => m.mealType === 'BREAKFAST'),
    LUNCH: meals.filter((m) => m.mealType === 'LUNCH'),
    DINNER: meals.filter((m) => m.mealType === 'DINNER'),
    SNACK: meals.filter((m) => m.mealType === 'SNACK'),
  };

  return (
    <div className="meal-list-container">
      <div className="meal-list-header">
        <div>
          <h3 className="section-title">🍽️ Meals for {selectedDate}</h3>
          <p className="section-subtitle">Track your logged food items and calorie breakdown</p>
        </div>
        <button
          type="button"
          onClick={() => setShowQuickAdd(!showQuickAdd)}
          className="btn-quick-add"
        >
          {showQuickAdd ? 'Close' : '+ Quick Add Item'}
        </button>
      </div>

      {error && <div className="alert alert-danger mt-2">{error}</div>}

      {/* Manual Quick Add Form */}
      {showQuickAdd && (
        <form onSubmit={handleManualAdd} className="quick-add-form">
          <div className="quick-add-title">Add Custom / Cafeteria Item</div>
          <div className="quick-add-grid">
            <div className="form-group mb-0">
              <label>Meal</label>
              <select
                value={manualType}
                onChange={(e) => setManualType(e.target.value)}
                className="select-input"
              >
                <option value="BREAKFAST">Breakfast</option>
                <option value="LUNCH">Lunch</option>
                <option value="DINNER">Dinner</option>
                <option value="SNACK">Snack</option>
              </select>
            </div>

            <div className="form-group mb-0">
              <label>Food Item Name</label>
              <input
                type="text"
                placeholder="e.g. 1 cup White Rice, Pork Sinigang"
                value={productName}
                onChange={(e) => setProductName(e.target.value)}
                required
                className="text-input"
              />
            </div>

            <div className="form-group mb-0">
              <label>Calories / Serving</label>
              <input
                type="number"
                placeholder="e.g. 200"
                min="0"
                value={caloriesPerServing}
                onChange={(e) => setCaloriesPerServing(e.target.value)}
                required
                className="text-input"
              />
            </div>

            <div className="form-group mb-0">
              <label>Servings</label>
              <input
                type="number"
                step="0.1"
                min="0.1"
                value={servings}
                onChange={(e) => setServings(e.target.value)}
                required
                className="text-input"
              />
            </div>
          </div>

          <div className="quick-add-actions">
            <button type="submit" className="btn-primary" disabled={adding}>
              {adding ? 'Saving...' : 'Save to Diary'}
            </button>
          </div>
        </form>
      )}

      {/* 4 Category Columns/Cards */}
      <div className="meal-categories-grid">
        {categories.map((cat) => {
          const categoryMeals = grouped[cat.key] || [];
          const catTotal = categoryMeals.reduce((sum, m) => sum + (m.totalCalories || 0), 0);

          return (
            <div key={cat.key} className="meal-category-card">
              <div className="cat-header">
                <h4>{cat.title}</h4>
                <span className="cat-subtotal">{catTotal} kcal</span>
              </div>

              {categoryMeals.length === 0 ? (
                <div className="empty-category-notice">No items logged</div>
              ) : (
                <ul className="logged-items-list">
                  {categoryMeals.map((meal) => (
                    <li key={meal.id} className="logged-item">
                      <div className="logged-item-info">
                        <span className="logged-product-name">{meal.productName}</span>
                        <span className="logged-item-meta">
                          {meal.servings} serving{meal.servings > 1 ? 's' : ''} &bull;{' '}
                          {meal.caloriesPerServing} kcal/ea
                        </span>
                      </div>
                      <div className="logged-item-right">
                        <span className="logged-item-total">{meal.totalCalories} kcal</span>
                        <button
                          type="button"
                          onClick={() => handleDelete(meal)}
                          disabled={deletingId === meal.id}
                          className="btn-delete-meal"
                          title="Delete entry"
                        >
                          &times;
                        </button>
                      </div>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
