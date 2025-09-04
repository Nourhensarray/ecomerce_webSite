import React, { useEffect, useState } from "react";
import OrderService from "./OrderService";
import { useParams, useNavigate } from "react-router-dom";

const UpdateOrderStatus = () => {
  const { id } = useParams(); // récupère l'id de l'URL
  const navigate = useNavigate();
  const [order, setOrder] = useState(null);
  const [newStatus, setNewStatus] = useState("");

  useEffect(() => {
    OrderService.getAllOrders()
      .then((res) => {
        const foundOrder = res.data.find((o) => o.id === parseInt(id));
        if (foundOrder) {
          setOrder(foundOrder);
          setNewStatus(foundOrder.status);
        }
      })
      .catch((err) => console.error("Erreur chargement commande :", err));
  }, [id]);

  const handleUpdate = () => {
  if (!newStatus || newStatus === order.status) return;

  if (order.status === "confirmée" && newStatus === "livrée") {
    OrderService.updateOrderStatus(order.id, "confirmée")
      .then(() => navigate("/admin/orders"))
      .catch((err) => console.error("Erreur mise à jour :", err));
  } else if (order.status === "livrée" && newStatus === "en retour") {
    OrderService.updateOrderStatus(order.id, "livrée")
      .then(() => navigate("/admin/orders"))
      .catch((err) => console.error("Erreur mise à jour :", err));
  } else {
    alert("Changement de statut non autorisé.");
  }
};


  if (!order) return <div className="p-4">Chargement...</div>;

  return (
    <div className="max-w-md mx-auto mt-10 p-6 bg-white rounded shadow-md">
      <h2 className="text-xl font-bold mb-4">Modifier le statut de la commande #{order.id}</h2>

      <div className="mb-4">
        <label className="block mb-1 font-semibold">Statut actuel :</label>
        <div className="text-gray-700">{order.status}</div>
      </div>

      <div className="mb-4">
        <label className="block mb-1 font-semibold">Nouveau statut :</label>
        <select
          className="w-full border rounded px-3 py-2"
          value={newStatus}
          onChange={(e) => setNewStatus(e.target.value)}
        >
          <option value="confirmée">confirmée</option>
          <option value="livrée">livrée</option>
          <option value="en retour">en retour</option>
        </select>
      </div>

      <button
        onClick={handleUpdate}
        className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
      >
        Mettre à jour
      </button>
    </div>
  );
};

export default UpdateOrderStatus;
