import React, { useContext, useEffect, useState } from "react";
import { loadStripe } from "@stripe/stripe-js";
import {
  Elements,
  CardElement,
  useStripe,
  useElements,
} from "@stripe/react-stripe-js";
import { CartContext } from "./CartContext";
import { toast } from "react-toastify";
import { useNavigate } from "react-router-dom";

/* Ta clé publique TEST Stripe */
const stripePromise = loadStripe("pk_test_51RfPquB4zBLSI3PdaYUVxoQ0mCuF5M8cVcZR5D2ZxgwO2ZDHfhNvT8mtuuRXJsOFMy5GEVUpdJooHLs88npmeuzv00YX3zb9Wt");

const CheckoutForm = () => {
  const { cartItems, clearCart } = useContext(CartContext);
  const stripe = useStripe();
  const elements = useElements();
  const navigate = useNavigate();

  const [loading, setLoading] = useState(false);
  const [clientSecret, setClientSecret] = useState(null);

  // 1️⃣ Récupère le clientSecret dès que la page s’affiche
  useEffect(() => {
    const orderId = localStorage.getItem("orderId");
    const user = JSON.parse(localStorage.getItem("user") || "{}");
    console.log("useEffect - orderId:", orderId, "user token:", user.token);

    if (!orderId || !user.token) {
      toast.error("Aucun orderId ou token utilisateur trouvé !");
      return;
    }

    fetch("http://localhost:8080/api/orders/create-payment-intent", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${user.token}`,
      },
      body: JSON.stringify({ orderId: Number(orderId) }),
    })
      .then(async (r) => {
        console.log("Réponse API create-payment-intent status:", r.status);
        const data = await r.json().catch(() => ({}));
        if (!r.ok) {
          toast.error(data.error || "Erreur lors de la création du paiement");
          throw new Error(data.error || "Erreur lors de la création du paiement");
        }
        return data;
      })
      .then((d) => {
        console.log("Client secret reçu:", d.clientSecret);
        if (!d.clientSecret) {
          toast.error("Client secret non reçu !");
        }
        setClientSecret(d.clientSecret);
      })
      .catch((err) => {
        console.error("Erreur lors du fetch create-payment-intent:", err);
        toast.error("Impossible d'initialiser le paiement");
      });
  }, []);

  // 2️⃣ Soumission du paiement
  const handleSubmit = async (e) => {
    e.preventDefault();
    console.log("handleSubmit déclenché");

    if (!stripe || !elements) {
      toast.error("Stripe ou Elements non chargé");
      return;
    }
    if (!clientSecret) {
      toast.error("Client secret non disponible");
      return;
    }

    setLoading(true);

    const cardElement = elements.getElement(CardElement);
    if (!cardElement) {
      toast.error("Carte non trouvée dans le formulaire");
      setLoading(false);
      return;
    }

    try {
      const { error, paymentIntent } = await stripe.confirmCardPayment(clientSecret, {
        payment_method: { card: cardElement },
      });

      if (error) {
        toast.error(error.message);
        console.error("Erreur Stripe confirmCardPayment:", error);
        setLoading(false);
        return;
      }

      console.log("PaymentIntent reçu:", paymentIntent);

      if (paymentIntent.status === "succeeded") {
        const user = JSON.parse(localStorage.getItem("user") || "{}");
        const orderId = Number(localStorage.getItem("orderId"));

        const res = await fetch("http://localhost:8080/api/orders/confirm", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${user.token}`,
          },
          body: JSON.stringify({
            orderId,
            cartItems,
            email: user.email,
            stripePaymentIntentId: paymentIntent.id,
          }),
        });

        const data = await res.json().catch(() => ({}));

        if (res.ok) {
          toast.success("Paiement confirmé !");
          clearCart();
          localStorage.removeItem("cart");
          navigate("/thank-you");
        } else {
          toast.error(data.error || "Erreur serveur après le paiement");
          console.error("Erreur confirm-order:", data);
        }
      }
    } catch (ex) {
      toast.error("Erreur inattendue lors du paiement");
      console.error("Erreur inattendue:", ex);
    }

    setLoading(false);
  };

  return (
    <form onSubmit={handleSubmit} className="w-50 mx-auto mt-4">
      <CardElement options={{ hidePostalCode: true }} />
      <button className="btn btn-primary mt-3" disabled={!stripe || loading}>
        {loading ? "Paiement en cours..." : "Payer"}
      </button>
    </form>
  );
};

const CheckoutPage = () => (
  <div className="container py-5">
    <h2>Paiement sécurisé</h2>
    <Elements stripe={stripePromise}>
      <CheckoutForm />
    </Elements>
  </div>
);

export default CheckoutPage;
