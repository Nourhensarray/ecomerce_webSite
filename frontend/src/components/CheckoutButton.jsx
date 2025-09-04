import React, { useContext, useState } from "react";
import { useNavigate } from "react-router-dom";
import { CartContext } from "./CartContext";
import { toast } from "react-toastify";

const CheckoutButton = () => {
  const { cartItems } = useContext(CartContext);
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);

  const handleProceedToCheckout = async () => {
    if (!cartItems || cartItems.length === 0) {
      toast.warning("Votre panier est vide.");
      return;
    }

    const user = JSON.parse(localStorage.getItem("user"));
    if (!user || !user.email) {
      toast.error("Connectez-vous avant de commander.");
      navigate("/login");
      return;
    }

    setLoading(true);
    try {
      const response = await fetch("http://localhost:8080/api/cart/validate-cart", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(cartItems),
      });

      const data = await response.json();

      if (!response.ok || data.error) {
        toast.error(data.error || "Erreur de validation du panier.");
        setLoading(false);
        return;
      }

      toast.success("Panier validé !");
      navigate("/Payment");
    } catch (error) {
      toast.error("Erreur réseau.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <button
      onClick={handleProceedToCheckout}
      className="bg-pink-500 text-white px-4 py-2 rounded"
      disabled={loading}
    >
      {loading ? "Vérification..." : "Paasser à la Caisse"}
    </button>
  );
};

export default CheckoutButton;
