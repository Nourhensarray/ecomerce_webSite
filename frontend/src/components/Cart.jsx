import React, { useContext, useEffect, useState } from 'react';
import { CartContext } from './CartContext';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';

const Cart = () => {
  const { cart, setCart, removeFromCart } = useContext(CartContext);
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [cartWithDetails, setCartWithDetails] = useState([]);

  // 🔄 Récupérer l'utilisateur
  const getUser = () => JSON.parse(localStorage.getItem("user") || "{}");

  // 🔄 Initialiser le panier depuis localStorage
  useEffect(() => {
    const storedCart = JSON.parse(localStorage.getItem("cart") || "[]");
    setCart(storedCart);
  }, [setCart]);

  // ⚙️ Enrichir le panier avec les infos produit depuis la DB
  useEffect(() => {
    async function enrichCart() {
      if (!cart || cart.length === 0) {
        setCartWithDetails([]);
        return;
      }

      try {
        const detailedItems = await Promise.all(
          cart.map(async (item) => {
            try {
              const res = await fetch(`http://localhost:8080/api/products/${item.productId}`);
              if (!res.ok) throw new Error('Produit non trouvé');
              const product = await res.json();

              return {
                productId: item.productId,
                size: item.size,
                quantity: item.quantity ?? 1,
                name: product.name ?? "Produit inconnu",
                img: product.img ?? "",
                unitPrice: product.price ?? 0, // prix depuis DB
              };
            } catch {
              return {
                productId: item.productId,
                size: item.size,
                quantity: item.quantity ?? 1,
                name: "Produit inconnu",
                img: "",
                unitPrice: 0,
              };
            }
          })
        );

        setCartWithDetails(detailedItems);
      } catch {
        toast.error("Erreur lors de la récupération des détails du produit.");
      }
    }

    enrichCart();
  }, [cart]);

  // 🔹 Calcul des totaux
  const subtotal = cartWithDetails.reduce(
    (acc, item) => acc + (item.unitPrice ?? 0) * (item.quantity ?? 0),
    0
  );
  const shipping = 0;
  const total = subtotal + shipping;

  // 🔄 Supprimer du panier et mettre à jour localStorage
  const handleRemove = (productId, size) => {
    removeFromCart(productId, size);
    const updatedCart = cart.filter(item => item.productId !== productId || item.size !== size);
    setCart(updatedCart);
    localStorage.setItem("cart", JSON.stringify(updatedCart));
  };

  // 🔄 Validation du panier
  const handleProceedToCheckout = async () => {
    const user = getUser();
    if (!user?.token || !user?.email) {
      toast.error("Connectez-vous avant de commander.");
      navigate("/login");
      return;
    }

    if (!cartWithDetails.length) {
      toast.warning("Votre panier est vide.");
      return;
    }

    const cartPayload = cartWithDetails.map(item => ({
      productId: item.productId,
      quantity: item.quantity,
      size: item.size,
      unitPrice: item.unitPrice,
    }));

    setLoading(true);
    try {
      const response = await fetch("http://localhost:8080/api/cart/validate-cart", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${user.token}`,
        },
        body: JSON.stringify(cartPayload),
      });

      const data = await response.json();
      if (!response.ok || data.error) {
        toast.error(data.error || "Erreur de validation du panier.");
        return;
      }

      const newOrderId = data.orderId || data.id;
      if (!newOrderId) {
        toast.error("ID de commande non reçu");
        return;
      }

      localStorage.setItem("orderId", newOrderId);
      toast.success("Panier validé !");
      navigate("/checkout");
    } catch {
      toast.error("Erreur réseau. Veuillez réessayer.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="cart-page">
      <h2>Votre Panier</h2>
      {!cartWithDetails.length ? (
        <p>Votre panier est vide.</p>
      ) : (
        <>
          <div className="cart-container">
            <table className="cart-table">
              <thead>
                <tr>
                  <th>SUPPRIMER</th>
                  <th>IMAGE</th>
                  <th>PRODUIT</th>
                  <th>PRIX</th>
                  <th>QUANTITÉ</th>
                  <th>Sous-total</th>
                </tr>
              </thead>
              <tbody>
                {cartWithDetails.map((item, index) => (
                  <tr key={index}>
                    <td>
                      <button onClick={() => handleRemove(item.productId, item.size)}>×</button>
                    </td>
                    <td>
                      {item.img ? (
                        <img src={item.img} alt={item.name} style={{ width: '80px', height: 'auto' }} />
                      ) : (
                        <span>Aucune image</span>
                      )}
                    </td>
                    <td>{item.name}</td>
                    <td>{(item.unitPrice ?? 0).toFixed(2)} DT</td>
                    <td>{item.quantity}</td>
                    <td>{((item.unitPrice ?? 0) * (item.quantity ?? 0)).toFixed(2)} DT</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="cart-summary">
            <img
              src="https://media.giphy.com/media/v1.Y2lkPTc5MGI3NjExd3kzdnk1c2RzbGh3NGNlMXE5eGpmODVnNGtnOXZsZWJqMDQyY213aSZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/t3ulC4smGqHBC3TtAq/giphy.gif"
              alt="Animation promotion"
              className="sale-banner"
            />
            <div className="cart-totals">
              <h3>Total du Panier</h3>
              <table>
                <tbody>
                  <tr>
                    <td>Sous-total du panier</td>
                    <td>{subtotal.toFixed(2)} DT</td>
                  </tr>
                  <tr>
                    <td>Livraison</td>
                    <td>Gratuite</td>
                  </tr>
                  <tr>
                    <td><strong>Total</strong></td>
                    <td><strong>{total.toFixed(2)} DT</strong></td>
                  </tr>
                </tbody>
              </table>
              <button onClick={handleProceedToCheckout} className="checkout-button" disabled={loading}>
                {loading ? "Vérification..." : "Passer à la Caisse"}
              </button>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default Cart;
