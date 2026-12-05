import React, { useState } from 'react';
import { fetchProductByBarcode, searchProductsByName, logNewMeal } from '../api';

/**
 * Component for searching foods via Open Food Facts (Barcode or Name),
 * with serving selection and direct "Add to Diary" capability.
 */
export default function FoodSearch({ selectedDate, onMealLogged }) {
  const [searchMode, setSearchMode] = useState('barcode'); // 'barcode' or 'name'
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [results, setResults] = useState([]);
  const [hasSearched, setHasSearched] = useState(false);

  // Meal logging drawer/form state per selected item
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [mealType, setMealType] = useState('BREAKFAST');
  const [servings, setServings] = useState('1');
  const [addingMeal, setAddingMeal] = useState(false);
  const [addSuccess, setAddSuccess] = useState('');

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) return;

    setError('');
    setAddSuccess('');
    setLoading(true);
    setHasSearched(true);
    setResults([]);
    setSelectedProduct(null);

    try {
      if (searchMode === 'barcode') {
        const product = await fetchProductByBarcode(query.trim());
        if (product) {
          setResults([product]);
        } else {
          setResults([]);
        }
      } else {
        const productList = await searchProductsByName(query.trim());
        setResults(productList || []);
      }
    } catch (err) {
      if (err.status === 404) {
        setResults([]);
      } else if (err.status === 503 || err.status === 504) {
        setError(err.message || 'Food database is currently unavailable. Please try again later.');
      } else {
        setError(err.message || 'Unable to retrieve product information. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleOpenAddForm = (product) => {
    setSelectedProduct(product);
    setServings('1');
    setAddSuccess('');
    setError('');
  };

  const handleAddMeal = async (e) => {
    e.preventDefault();
    if (!selectedProduct) return;

    const numServings = Number(servings);
    if (!numServings || numServings <= 0) {
      setError('Servings must be greater than zero.');
      return;
    }

    setAddingMeal(true);
    setError('');
    try {
      await logNewMeal({
        entryDate: selectedDate,
        mealType,
        productName: selectedProduct.productName,
        barcode: selectedProduct.barcode || null,
        servings: numServings,
        caloriesPerServing: selectedProduct.caloriesPerServing || 0,
      });

      setAddSuccess(`Added "${selectedProduct.productName}" to ${mealType.toLowerCase()}!`);
      setSelectedProduct(null);
      if (onMealLogged) {
        onMealLogged();
      }
    } catch (err) {
      setError(err.message || 'Failed to log meal entry.');
    } finally {
      setAddingMeal(false);
    }
  };

  return (
    <div className="food-search-card">
      <div className="search-header">
        <h3 className="section-title">🔍 Find Food & Barcode Lookup</h3>
        <p className="section-subtitle">Search grocery items or instant snacks via Open Food Facts</p>
      </div>

      {/* Search Mode Toggle */}
      <div className="search-mode-tabs">
        <button
          type="button"
          onClick={() => {
            setSearchMode('barcode');
            setResults([]);
            setHasSearched(false);
            setQuery('');
            setError('');
          }}
          className={`tab-btn ${searchMode === 'barcode' ? 'active' : ''}`}
        >
          📷 Search by Barcode
        </button>
        <button
          type="button"
          onClick={() => {
            setSearchMode('name');
            setResults([]);
            setHasSearched(false);
            setQuery('');
            setError('');
          }}
          className={`tab-btn ${searchMode === 'name' ? 'active' : ''}`}
        >
          🏷️ Search by Product Name
        </button>
      </div>

      {/* Search Form */}
      <form onSubmit={handleSearch} className="search-input-group">
        <input
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder={searchMode === 'barcode' ? 'Enter barcode (e.g. 5449000000996)' : 'Enter food name (e.g. Coke, Pancit Canton)'}
          className="search-input"
          disabled={loading}
          required
        />
        <button type="submit" className="btn-primary btn-search" disabled={loading}>
          {loading ? 'Searching...' : 'Search'}
        </button>
      </form>

      {/* Notifications */}
      {addSuccess && <div className="alert alert-success mt-2" role="status">{addSuccess}</div>}
      {error && <div className="alert alert-danger mt-2" role="alert">{error}</div>}

      {/* Search Results Display */}
      {loading && (
        <div className="search-loading">
          <div className="spinner"></div>
          <span>Contacting Open Food Facts database...</span>
        </div>
      )}

      {!loading && hasSearched && results.length === 0 && !error && (
        <div className="search-empty">
          <p>No products found matching your search. Try another barcode or keyword.</p>
        </div>
      )}

      {!loading && results.length > 0 && (
        <div className="search-results-list">
          {results.map((item, idx) => (
            <div key={item.barcode || idx} className="product-result-item">
              <div className="product-thumb-container">
                {item.imageUrl ? (
                  <img src={item.imageUrl} alt={item.productName} className="product-thumb" />
                ) : (
                  <div className="product-thumb-placeholder">🥗</div>
                )}
              </div>
              <div className="product-details">
                <h4 className="product-name">{item.productName}</h4>
                <div className="product-meta">
                  <span className="badge-cal">{item.caloriesPerServing || 0} kcal</span>
                  <span className="badge-serving">per {item.servingSize || 'serving'}</span>
                  {item.barcode && <span className="badge-barcode">UPC: {item.barcode}</span>}
                </div>
              </div>
              <button
                type="button"
                onClick={() => handleOpenAddForm(item)}
                className="btn-add-food"
              >
                + Add to Diary
              </button>
            </div>
          ))}
        </div>
      )}

      {/* Add to Diary Modal / Inline Form */}
      {selectedProduct && (
        <div className="add-diary-modal">
          <div className="add-diary-content">
            <h4>Add to Food Diary</h4>
            <p className="item-to-add">
              <strong>{selectedProduct.productName}</strong> ({selectedProduct.caloriesPerServing} kcal / serving)
            </p>

            <form onSubmit={handleAddMeal} className="add-meal-form">
              <div className="form-row">
                <div className="form-group flex-1">
                  <label htmlFor="mealTypeSelect">Meal Category</label>
                  <select
                    id="mealTypeSelect"
                    value={mealType}
                    onChange={(e) => setMealType(e.target.value)}
                    disabled={addingMeal}
                    className="select-input"
                  >
                    <option value="BREAKFAST">🍳 Breakfast</option>
                    <option value="LUNCH">🍛 Lunch</option>
                    <option value="DINNER">🍲 Dinner</option>
                    <option value="SNACK">🍪 Snack</option>
                  </select>
                </div>

                <div className="form-group flex-1">
                  <label htmlFor="servingsInput">Servings</label>
                  <input
                    id="servingsInput"
                    type="number"
                    step="0.1"
                    min="0.1"
                    value={servings}
                    onChange={(e) => setServings(e.target.value)}
                    required
                    disabled={addingMeal}
                    className="servings-input"
                  />
                </div>
              </div>

              <div className="total-calc-preview">
                Total Calories:{' '}
                <strong>
                  {Math.round((Number(servings) || 0) * (selectedProduct.caloriesPerServing || 0))}{' '}
                  kcal
                </strong>
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  onClick={() => setSelectedProduct(null)}
                  className="btn-secondary"
                  disabled={addingMeal}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn-primary"
                  disabled={addingMeal}
                >
                  {addingMeal ? 'Adding...' : 'Confirm & Log Meal'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
