/**
 * NutriScan API Client
 * 
 * Centralized fetch wrapper that automatically includes HTTP session cookies
 * ('credentials: include') to support Spring Security session-based auth.
 */

const API_BASE_URL = 'http://localhost:8081';

export async function apiFetch(endpoint, options = {}) {
  const url = endpoint.startsWith('http') ? endpoint : `${API_BASE_URL}${endpoint}`;

  const headers = {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
    ...(options.headers || {}),
  };

  const config = {
    ...options,
    headers,
    // CRITICAL: Must be 'include' so that JSESSIONID cookie is sent with every request
    credentials: 'include',
  };

  let response;
  try {
    response = await fetch(url, config);
  } catch (networkErr) {
    const error = new Error('Unable to connect to the server. Please try again later.');
    error.status = 0;
    throw error;
  }

  // Try to parse JSON response body
  let data = null;
  const contentType = response.headers.get('content-type');
  if (contentType && contentType.includes('application/json')) {
    try {
      data = await response.json();
    } catch (e) {
      data = null;
    }
  }

  // Handle non-2xx HTTP responses
  if (!response.ok) {
    const errorMessage = data?.error || data?.message || `Request failed with status ${response.status}`;
    const error = new Error(errorMessage);
    error.status = response.status;
    error.data = data;
    throw error;
  }

  return data;
}

// =========================================================
// Increment 3 API Helpers
// =========================================================

// Daily Calorie Target
export const getCalorieTarget = () => apiFetch('/api/target');
export const updateCalorieTarget = (dailyCalories) => apiFetch('/api/target', {
  method: 'POST',
  body: JSON.stringify({ dailyCalories: Number(dailyCalories) }),
});

// Meals & Diary
export const getMealsByDate = (date) => apiFetch(`/api/meals?date=${date}`);
export const getMealSummaryByDate = (date) => apiFetch(`/api/meals/summary?date=${date}`);
export const logNewMeal = (mealData) => apiFetch('/api/meals', {
  method: 'POST',
  body: JSON.stringify(mealData),
});
export const removeMeal = (mealId) => apiFetch(`/api/meals/${mealId}`, {
  method: 'DELETE',
});

// Open Food Facts Product Lookup
export const fetchProductByBarcode = (barcode) => apiFetch(`/api/products/barcode/${encodeURIComponent(barcode)}`);
export const searchProductsByName = (name) => apiFetch(`/api/products/search?name=${encodeURIComponent(name)}`);
