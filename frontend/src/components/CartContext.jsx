import React, { createContext, useEffect, useState } from "react";
import { toast } from "react-toastify";

export const CartContext = createContext();

const API = "http://localhost:8080/api/cart";

const CartProvider = ({ children }) => {
  /* ---------------- état local synchronisé avec localStorage ---------------- */
  const [cart, setCart] = useState(() => {
    try {
      const saved = localStorage.getItem("cart");
      return saved ? JSON.parse(saved) : [];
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
    quantity: item.quantity,
    size: item.size,
  });

  /** Recharge le panier depuis le backend */
  const fetchRemoteCart = async () => {
    const token = getToken();
    if (!token) return;

    try {
      const res = await fetch(API, { headers: { Authorization: `Bearer ${token}` } });
      if (!res.ok) throw new Error();
      const data = await res.json();
      setCart(data);
    } catch {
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

  const addToCart = (item) => {
  const user = JSON.parse(localStorage.getItem("user"));
  const token = user?.token;

  if (!token) {
    toast.error("Vous devez vous connecter pour ajouter un produit.");
    return false;
  }

  // Find if the item already exists in cart (by productId and size)
  setCart(prev => {
    const exists = prev.find(p => p.productId === item.productId && p.size === item.size);
    if (exists) {
      return prev.map(p =>
        p.productId === item.productId && p.size === item.size
          ? { ...p, quantity: p.quantity + item.quantity }
          : p
      );
    }
    return [...prev, item];
  });

  // ⚠️ Only send the correct structure expected by your backend DTO
  const dto = {
    productId: item.productId,
    quantity: item.quantity,
    size: item.size,
    
  };

  fetch("http://localhost:8080/api/cart", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify(dto),
  })
    .then(res => {
      if (!res.ok) throw new Error("Erreur lors de l'enregistrement");
      return res.json();
    })
    
    .catch(() => {
      toast.error("Erreur lors de la synchronisation du panier.");
    });

  return true;
};


  /** Supprime un article (all sizes distinctes) */
  /** Supprime un article (clé = productId + size) localement + backend */
const removeFromCart = async (productId, size) => {
  const token = getToken();

  /* ---------- 1. Optimistic update : on retire tout de suite l’item du state ---------- */
  setCart(prev =>
    prev.filter(p => !(p.productId === productId && p.size === size))
  );

  /* ---------- 2. Pas connecté → on s’arrête là (suppression uniquement locale) ---------- */
  if (!token) return;

  /* ---------- 3. Suppression côté serveur ---------- */
  try {
    const res = await fetch(
      `${API}/${productId}/${encodeURIComponent(size)}`, // encodeURIComponent évite les problèmes d’URL
      {
        method: "DELETE",
        headers: { Authorization: `Bearer ${token}` },
      }
    );

    if (!res.ok) {
      toast.error("Suppression refusée par le serveur.");
      /* On se resynchronise pour remettre l’item si besoin */
      await fetchRemoteCart();
      return;
    }

    /* (Facultatif) on recharge pour être certain d’avoir la même source de vérité */
    await fetchRemoteCart();
    toast.info("Produit supprimé du panier.");
  } catch (err) {
    toast.error("Erreur réseau, annulation de la suppression.");
    /* On remet l’item dans le state si la requête a échoué */
    await fetchRemoteCart();
  }
};


  /** Vide complètement le panier local + backend */
  const clearCart = async () => {
    setCart([]);
    const token = getToken();
    if (token) await fetchRemoteCart(); // selon ta logique backend (endpoint /clear à implémenter éventuellement)
  };

  /* ---------------- provider ---------------- */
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
