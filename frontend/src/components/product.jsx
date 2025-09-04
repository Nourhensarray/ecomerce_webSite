import React, { useEffect, useState, useContext } from "react";
import { useParams, Link, useNavigate } from 'react-router-dom';
import { CartContext } from './CartContext';
import { toast } from "react-toastify";

const Product = () => {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
  const [allProducts, setAllProducts] = useState([]);
  const [selectedSize, setSelectedSize] = useState('');
  const [quantity, setQuantity] = useState(1);

  const { addToCart } = useContext(CartContext);
  const navigate = useNavigate();

  useEffect(() => {
    fetch(`http://localhost:8080/api/products/${id}`)
      .then((res) => res.json())
      .then((data) => setProduct(data))
      .catch((err) => console.error('Échec du chargement du produit :', err));
  }, [id]);

  useEffect(() => {
    fetch('http://localhost:8080/api/products')
      .then((res) => res.json())
      .then((data) => setAllProducts(data))
      .catch((err) => console.error('Échec du chargement de tous les produits :', err));
  }, []);

  const handleAddToCart = () => {
    const user = JSON.parse(localStorage.getItem("user"));

    if (!selectedSize) {
      toast.warning("Veuillez sélectionner une taille.");
      return;
    }

    if (!user || !user.email) {
      toast.error("Vous devez être connecté pour ajouter des produits au panier.");
      navigate("/login");
      return;
    }

    const added = addToCart({
      productId: product.id,
      name: product.name,
      img: product.img,
      unitPrice: product.price,
      size: selectedSize,
      quantity,
    });

    if (added) {
      toast.success("Produit ajouté au panier !");
    }
  }

  if (!product) {
    return <div style={{ padding: '20px' }}>Chargement...</div>;
  }

  return (
    <div className="product-page">
      {/* Produit actuel */}
      <div className="product-details-container">
        <div className="image-section">
          <img src={product.img} alt={product.name} />
        </div>
        <div className="details-section">
          <p className="breadcrumb">{product.category}</p>
          <h2>{product.name}</h2>
          <h3>{product.price.toFixed(2)} DT</h3>

          <select
            className="size-select"
            value={selectedSize}
            onChange={(e) => setSelectedSize(e.target.value)}
          >
            <option value="">Sélectionnez la taille</option>
            {product.sizes?.split(',').map((size, index) => (
              <option key={index} value={size.trim()}>
                {size.trim()}
              </option>
            ))}
          </select>

          <div className="quantity-cart">
            <input 
              type="number" 
              min="1"
              value={quantity}
              onChange={(e) => {
                const val = parseInt(e.target.value);
                setQuantity(isNaN(val) || val < 1 ? 1 : val);
              }} 
            />
            <button
              className="add-to-cart"
              onClick={handleAddToCart}
            >
              Ajouter au panier
            </button>
          </div>

          <h4>Détails du produit</h4>
          <p>{product.detail}</p>
        </div>
      </div>

      {/* Produits similaires - Liste verticale */}
      <section id="product1">
        <h2>Produits similaires</h2>

        {allProducts
          .filter(p => p.id !== product.id && p.category === product.category)
          .length === 0 ? (
          <p style={{ marginTop: '1rem' }}>Aucun produit similaire trouvé.</p>
        ) : (
          <div className="pro-container">
            {allProducts
              .filter(p => p.id !== product.id && p.category === product.category)
              .map((p) => (
                <div className="pro" key={p.id}>
                  <img src={p.img} alt={p.name} />
                  <div className="des">
                    <h5>{p.name}</h5>
                    <p style={{ fontSize: '14px', color: '#666' }}>{p.detail}</p>
                    <h4>{p.price.toFixed(2)} DT</h4>
                  </div>
                  <Link to={`/product/${p.id}`}>
                    <i className="fal fa-shopping-cart cart">🛒</i>
                  </Link>
                </div>
              ))}
          </div>
        )}
      </section>
    </div>
  );
};

export default Product;
