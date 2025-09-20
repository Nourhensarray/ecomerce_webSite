import React, { useEffect, useState } from "react";
import OrderService from "./OrderService"; // ajuste le chemin si nécessaire
import "./orderList.css";

const OrdersList = () => {
  const [orders, setOrders] = useState([]);

  // Charger les commandes sauf "en attente"
  const fetchOrders = () => {
    OrderService.getAllOrders()
      .then((res) => setOrders(res.data))
      .catch((err) => console.error("Erreur chargement commandes :", err));
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  const handleStatusUpdate = (orderId, currentStatus) => {
    OrderService.updateOrderStatus(orderId, currentStatus)
      .then(() => {
        fetchOrders(); // recharger la liste
      })
      .catch((err) => {
        alert("Erreur mise à jour : " + err);
      });
  };

  return (
    <div className="orders-container">
      <div className="orders-content">
        {/* Header */}
        <div className="orders-header">
          <h1 className="orders-title">Liste des Commandes</h1>
          <p className="orders-subtitle">Gérez vos commandes (hors en attente)</p>
        </div>

        {/* Search Bar */}
        <div className="orders-search-bar">
          <div className="search-container">
            <div className="search-input-container">
              <input
                type="text"
                placeholder="Rechercher une commande..."
                className="search-input"
              />
            </div>
            <div className="search-results-count">
              {orders.length} commande(s) trouvée(s)
            </div>
          </div>
        </div>

        {/* Orders Table */}
        <div className="orders-table-container">
          {orders.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-title">Aucune commande trouvée</div>
              <div className="empty-state-subtitle">
                Les commandes apparaîtront ici une fois créées
              </div>
            </div>
          ) : (
            <table className="orders-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Client</th>
                  <th>Montant</th>
                  <th>Statut</th>
                  <th>Date</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {orders.map((order) => (
                  <tr key={order.id}>
                    <td className="order-id-cell">{order.id}</td>
                    <td>
                      <div className="client-cell">
                        <div className="client-avatar">
                          {order.userId
                            ? order.userId.toString().charAt(0)
                            : "?"}
                        </div>
                        <div className="client-info">
                          <div className="client-name">
                            {order.userId
                              ? `Client #${order.userId}`
                              : "Utilisateur inconnu"}
                          </div>
                          <div className="client-id">
                            ID: {order.userId ?? "—"}
                          </div>
                        </div>
                      </div>
                    </td>
                    <td className="amount-cell">{order.totalAmount} TND</td>
                    <td>
                      <span
                        className={`status-badge status-${order.status.replace(
                          " ",
                          "-"
                        )}`}
                      >
                        {order.status}
                      </span>
                    </td>
                    <td className="date-cell">
                      {order.updatedAt
                        ? new Date(order.updatedAt).toLocaleDateString()
                        : "—"}
                    </td>
                    <td>
                      <div className="action-cell">
                        {(order.status === "confirmée" ||
                          order.status === "livrée") && (
                          <button
                            className="action-button"
                            onClick={() =>
                              handleStatusUpdate(order.id, order.status)
                            }
                          >
                            {order.status === "confirmée"
                              ? "Passer à livrée"
                              : "Passer à en retour"}
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
};

export default OrdersList;
