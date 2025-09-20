import React, { useEffect, useState } from "react";
import OrderService from "./OrderService";
import { useParams, useNavigate } from "react-router-dom";

const UpdateOrderStatus = () => {
  const { id } = useParams(); // récupère l'id de l'URL
  const navigate = useNavigate();
  const [order, setOrder] = useState(null);
  const [newStatus, setNewStatus] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    OrderService.getAllOrders()
      .then((res) => {
        const foundOrder = res.data.find((o) => o.id === parseInt(id));
        if (foundOrder) {
          setOrder(foundOrder);
          setNewStatus(foundOrder.status);
        } else {
          setError("Commande non trouvée");
        }
      })
      .catch((err) => {
        console.error("Erreur chargement commande :", err);
        setError("Erreur lors du chargement de la commande");
      });
  }, [id]);

  const handleUpdate = async () => {
    if (!newStatus || newStatus === order.status) {
      alert("Veuillez sélectionner un nouveau statut différent de l'actuel");
      return;
    }

    // Validation des transitions autorisées
    const validTransitions = {
      "confirmée": ["livrée"],
      "livrée": ["en retour"],
      "en retour": [] // aucune transition autorisée depuis "en retour"
    };

    if (!validTransitions[order.status]?.includes(newStatus)) {
      alert(`Changement de statut non autorisé: ${order.status} → ${newStatus}`);
      return;
    }

    setLoading(true);
    setError("");

    try {
      // Call the service with the current status (the service will determine the next status)
      await OrderService.updateOrderStatus(order.id, order.status);
      
      alert("Statut mis à jour avec succès!");
      navigate("/admin/orders");
    } catch (err) {
      console.error("Erreur mise à jour :", err);
      
      // Better error handling
      if (err.response?.status === 403) {
        setError("Accès refusé. Vous devez être administrateur pour effectuer cette action.");
      } else if (err.response?.status === 404) {
        setError("Commande non trouvée.");
      } else if (err.response?.data?.error) {
        setError(err.response.data.error);
      } else {
        setError("Erreur lors de la mise à jour du statut");
      }
    } finally {
      setLoading(false);
    }
  };

  // Get available next statuses based on current status
  const getAvailableStatuses = (currentStatus) => {
    const statusFlow = {
      "confirmée": ["confirmée", "livrée"],
      "livrée": ["livrée", "en retour"],
      "en retour": ["en retour"] // no further transitions
    };
    return statusFlow[currentStatus] || ["confirmée", "livrée", "en retour"];
  };

  if (error && !order) {
    return (
      <div className="max-w-md mx-auto mt-10 p-6 bg-red-50 border border-red-200 rounded shadow-md">
        <h2 className="text-xl font-bold mb-4 text-red-700">Erreur</h2>
        <p className="text-red-600">{error}</p>
        <button
          onClick={() => navigate("/admin/orders")}
          className="mt-4 bg-gray-600 text-white px-4 py-2 rounded hover:bg-gray-700"
        >
          Retour à la liste
        </button>
      </div>
    );
  }

  if (!order) {
    return (
      <div className="max-w-md mx-auto mt-10 p-6 bg-white rounded shadow-md">
        <div className="text-center">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p>Chargement...</p>
        </div>
      </div>
    );
  }

  const availableStatuses = getAvailableStatuses(order.status);
  const canUpdate = newStatus !== order.status && availableStatuses.includes(newStatus);

  return (
    <div className="max-w-md mx-auto mt-10 p-6 bg-white rounded shadow-md">
      <h2 className="text-xl font-bold mb-4">
        Modifier le statut de la commande #{order.id}
      </h2>

      {error && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 rounded text-red-700">
          {error}
        </div>
      )}

      <div className="mb-4">
        <label className="block mb-1 font-semibold">Statut actuel :</label>
        <div className="text-gray-700 font-medium">{order.status}</div>
      </div>

      <div className="mb-4">
        <label className="block mb-1 font-semibold">Nouveau statut :</label>
        <select
          className="w-full border rounded px-3 py-2 focus:outline-none focus:border-blue-500"
          value={newStatus}
          onChange={(e) => setNewStatus(e.target.value)}
          disabled={loading}
        >
          {availableStatuses.map((status) => (
            <option key={status} value={status}>
              {status}
            </option>
          ))}
        </select>
      </div>

      {/* Show transition info */}
      <div className="mb-4 p-3 bg-blue-50 border border-blue-200 rounded text-sm">
        <p className="text-blue-700">
          <strong>Transitions autorisées :</strong>
        </p>
        <ul className="text-blue-600 mt-1">
          <li>• confirmée → livrée</li>
          <li>• livrée → en retour</li>
        </ul>
      </div>

      <div className="flex space-x-3">
        <button
          onClick={handleUpdate}
          disabled={!canUpdate || loading}
          className={`flex-1 px-4 py-2 rounded font-medium ${
            canUpdate && !loading
              ? "bg-blue-600 text-white hover:bg-blue-700"
              : "bg-gray-300 text-gray-500 cursor-not-allowed"
          }`}
        >
          {loading ? (
            <>
              <span className="inline-block animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-2"></span>
              Mise à jour...
            </>
          ) : (
            "Mettre à jour"
          )}
        </button>

        <button
          onClick={() => navigate("/admin/orders")}
          className="bg-gray-600 text-white px-4 py-2 rounded hover:bg-gray-700"
          disabled={loading}
        >
          Annuler
        </button>
      </div>

      {/* Debug info (remove in production) */}
      {process.env.NODE_ENV === 'development' && (
        <div className="mt-4 p-3 bg-gray-50 border rounded text-xs">
          <p><strong>Debug:</strong></p>
          <p>Order ID: {order.id}</p>
          <p>Current Status: {order.status}</p>
          <p>Selected Status: {newStatus}</p>
          <p>Can Update: {canUpdate ? 'Yes' : 'No'}</p>
        </div>
      )}
    </div>
  );
};

export default UpdateOrderStatus;