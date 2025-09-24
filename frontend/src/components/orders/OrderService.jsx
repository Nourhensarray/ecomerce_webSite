import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/orders';

// Configure axios to include auth token automatically
const getAuthHeaders = () => {
  const token = localStorage.getItem('authToken') || sessionStorage.getItem('authToken');
  if (token) {
    return {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    };
  }
  return {
    'Content-Type': 'application/json'
  };
};

class OrderService {
  
  // Get all orders (admin only)
  // Get all orders (admin only)
getAllOrders() {
  return axios.get(`${API_BASE_URL}/admin`, {
    headers: getAuthHeaders()
  });
}


  // Update order status - FIXED METHOD
  updateOrderStatus(orderId, currentStatus) {
    // Determine next status based on current status
    let newStatus;
    switch (currentStatus) {
      case 'confirmée':
        newStatus = 'livrée';
        break;
      case 'livrée':
        newStatus = 'en retour';
        break;
      default:
        return Promise.reject('Status transition not allowed');
    }

    console.log(`Updating order ${orderId} from ${currentStatus} to ${newStatus}`);

    return axios.put(
      `${API_BASE_URL}/${orderId}/status`,
      { status: newStatus },
      {
        headers: getAuthHeaders()
      }
    );
  }

  // Alternative methods using specific endpoints
  markAsDelivered(orderId) {
    return axios.put(
      `${API_BASE_URL}/${orderId}/deliver`,
      {},
      {
        headers: getAuthHeaders()
      }
    );
  }

  markAsReturned(orderId) {
    return axios.put(
      `${API_BASE_URL}/${orderId}/return`,
      {},
      {
        headers: getAuthHeaders()
      }
    );
  }

  // Get overview stats
  getOverviewStats(startDate, endDate) {
    return axios.get(`${API_BASE_URL}/overview`, {
      params: { start: startDate, end: endDate },
      headers: getAuthHeaders()
    });
  }

  // Get sales per day
  getSalesPerDay(startDate, endDate) {
    return axios.get(`${API_BASE_URL}/sales-per-day`, {
      params: { start: startDate, end: endDate },
      headers: getAuthHeaders()
    });
  }

  // Create payment intent
  createPaymentIntent(orderId) {
    return axios.post(
      `${API_BASE_URL}/create-payment-intent`,
      { orderId },
      {
        headers: getAuthHeaders()
      }
    );
  }

  // Confirm order
  confirmOrder(orderData) {
    return axios.post(
      `${API_BASE_URL}/confirm`,
      orderData,
      {
        headers: getAuthHeaders()
      }
    );
  }

  // Clean old delivered orders
  cleanOldOrders() {
    return axios.delete(`${API_BASE_URL}/clean-old`, {
      headers: getAuthHeaders()
    });
  }

  // Debug method to check authentication
  checkAuth() {
    const token = localStorage.getItem('authToken') || sessionStorage.getItem('authToken');
    console.log('Current auth token:', token ? 'Present' : 'Missing');
    return !!token;
  }
}

export default new OrderService();