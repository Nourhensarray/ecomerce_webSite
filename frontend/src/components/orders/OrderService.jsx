import axios from "axios";

const API_URL = "http://localhost:8080/api/orders";


const getAllOrders = () => {
  return axios.get(`${API_URL}`);
};

const updateOrderStatus = (orderId, currentStatus) => {
  if (currentStatus === "confirmée") {
    return axios.put(`${API_URL}/${orderId}/deliver`);
  } else if (currentStatus === "livrée") {
    return axios.put(`${API_URL}/${orderId}/return`);
  }
  return Promise.reject("Statut non modifiable");
};

export default {
  getAllOrders,
  updateOrderStatus,
};
