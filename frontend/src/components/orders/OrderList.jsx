import React, { useEffect, useState } from "react";
import OrderService from "./OrderService"; // ajuste le chemin si nécessaire
import "./orderList.css";

const OrdersList = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  // Charger les commandes sauf "en attente"
  const fetchOrders = () => {
    setLoading(true);
    OrderService.getAllOrders()
      .then((res) => {
        console.log("📦 Réponse API :", res.data);
        // S'assurer que c'est bien un tableau
        setOrders(Array.isArray(res.data) ? res.data : []);
      })
      .catch((err) => {
        console.error("❌ Erreur chargement commandes :", err);
        setOrders([]);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchOrders();
  }, []);

const handleStatusUpdate = (orderId, currentStatus) => {
  OrderService.updateOrderStatus(orderId, currentStatus)
    .then(() => {
      // mettre à jour localement le state
      setOrders((prevOrders) =>
        prevOrders.map((o) =>
          o.id === orderId
            ? {
                ...o,
                status:
                  currentStatus === "confirmée"
                    ? "livrée"
                    : "en retour",
                updatedAt: new Date().toISOString(),
              }
            : o
        )
      );
    })
    .catch((err) => {
      alert("Erreur mise à jour : " + (err.response?.data?.error || err));
    });
};


  return (
    <div className="orders-container">
      <div className="orders-content">
        <div className="orders-header">
          <h1 className="orders-title">Liste des Commandes</h1>
          <p className="orders-subtitle">Gérez vos commandes (hors en attente)</p>
        </div>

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
                          {order.userId ? order.userId.toString().charAt(0) : "?"}
                        </div>
                        <div className="client-info">
                          <div className="client-name">
                            {order.user?.name ?? `Client #${order.userId ?? "—"}`}
                          </div>
                          <div className="client-id">ID: {order.userId ?? "—"}</div>
                        </div>
                      </div>
                    </td>
                    <td className="amount-cell">{order.totalAmount ?? order.total} TND</td>
                    <td>
                      <span
                        className={`status-badge status-${order.status.replace(" ", "-")}`}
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
                        {(order.status === "confirmée" || order.status === "livrée") && (
                          <button
                            type="button"  // ✅ empêche le comportement submit par défaut
                            className="action-button"
                            onClick={(e) => {
                              e.preventDefault(); // ✅ bloque le refresh
                              handleStatusUpdate(order.id, order.status);
                            }}
                          >
                            {order.status === "confirmée" ? "Passer à livrée" : "Passer à en retour"}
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
