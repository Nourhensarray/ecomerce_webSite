import React, { createContext, useEffect, useState } from "react";
import { toast } from "react-toastify";

export const CartContext = createContext();

const API = "http://localhost:8080/api/cart";

const CartProvider = ({ children }) => {
  /* ---------------- état local synchronisé avec localStorage ---------------- */
  const [cart, setCart] = useState(() => {
    try {
      const saved = localStorage.getItem("cart");
      const parsed = saved ? JSON.parse(saved) : [];
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  });

  /* ---------------- utilitaires ---------------- */
  const getUser = () => JSON.parse(localStorage.getItem("user") || "null");
  const getToken = () => getUser()?.token ?? null;

  /** Convertit un item local → DTO backend */
  const toDto = (item) => ({
    productId: item.productId,
    quantity: item.quantity || 1,
    size: item.size || "default",
    unitPrice: item.unitPrice || item.priceFromDB || 0,
  });

  /** Recharge le panier depuis le backend */
  const fetchRemoteCart = async () => {
    const token = getToken();
    if (!token) return;

    try {
      const res = await fetch(API, {
        headers: {
          "Authorization": `Bearer ${token}`,
          "Content-Type": "application/json",
        },
      });
      if (!res.ok) throw new Error("Erreur serveur");
      const data = await res.json();
      setCart(Array.isArray(data.cartItems) ? data.cartItems : []); // ✅ toujours un tableau
    } catch (err) {
      console.error(err);
      toast.error("Erreur lors du chargement du panier.");
    }
  };

  /* ------------ hydrate depuis le backend au premier rendu ------------- */
  useEffect(() => {
    fetchRemoteCart();
  }, []);

  /* ------------ persistance locale ------------ */
  useEffect(() => {
    localStorage.setItem("cart", JSON.stringify(cart));
  }, [cart]);

  /* ---------------- actions exposées ---------------- */
  const addToCart = async (item) => {
    const token = getToken();
    if (!token) {
      toast.error("Vous devez vous connecter pour ajouter un produit.");
      return false;
    }

    // Mise à jour locale (optimistic)
    setCart((prev) => {
      const arrayPrev = Array.isArray(prev) ? prev : []; // ✅ sécurisation
      const exists = arrayPrev.find(
        (p) => p.productId === item.productId && p.size === item.size
      );
      if (exists) {
        return arrayPrev.map((p) =>
          p.productId === item.productId && p.size === item.size
            ? { ...p, quantity: p.quantity + (item.quantity || 1) }
            : p
        );
      }
      return [...arrayPrev, { ...item, quantity: item.quantity || 1 }];
    });

    // Envoi au backend
    const dto = toDto(item);

    try {
      const res = await fetch(API, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${token}`,
        },
        body: JSON.stringify(dto),
      });

      if (!res.ok) throw new Error("Erreur serveur lors de l'ajout");
      await fetchRemoteCart(); // resynchronisation
      toast.success("Produit ajouté au panier.");
      return true;
    } catch (err) {
      console.error(err);
      toast.error("Erreur lors de la synchronisation du panier.");
      await fetchRemoteCart();
      return false;
    }
  };

  const removeFromCart = async (productId, size) => {
    const token = getToken();
    if (!token) {
      toast.error("Vous devez vous connecter pour supprimer un produit.");
      return;
    }

    // Optimistic update
    setCart((prev) => (Array.isArray(prev) ? prev.filter((p) => !(p.productId === productId && p.size === size)) : []));

    try {
      const res = await fetch(`${API}/${productId}/${encodeURIComponent(size)}`, {
        method: "DELETE",
        headers: {
          "Authorization": `Bearer ${token}`,
        },
      });

      if (!res.ok) throw new Error("Suppression refusée par le serveur");
      await fetchRemoteCart();
      toast.info("Produit supprimé du panier.");
    } catch (err) {
      console.error(err);
      toast.error("Erreur réseau, annulation de la suppression.");
      await fetchRemoteCart();
    }
  };

  const clearCart = async () => {
    setCart([]);
    const token = getToken();
    if (token) {
      // tu peux créer un endpoint /cart/clear pour vider côté backend
      await fetchRemoteCart();
    }
  };

  return (
    <CartContext.Provider
      value={{
        cart,
        setCart,
        cartItems: cart,
        addToCart,
        removeFromCart,
        clearCart,
      }}
    >
      {children}
    </CartContext.Provider>
  );
};

export default CartProvider;
