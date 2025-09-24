
import { useState } from "react";

import axios from 'axios';

const NewsletterFooter = () => {
  const [email, setEmail] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!email.trim()) {
      alert("Please enter your email.");
      return;
    }

    try {
      const response = await axios.post("/api/newsletter/subscribe", {
  email: email,
});
      
      alert(response.data);
      setEmail("");
    } catch (error) {
      if (error.response) {
        alert(error.response.data);
      } else {
        alert("An error occurred. Please try again.");
      }
    }
  };

  
return (
  <>
    <section id="newsletter" className="section-p1 section-m1">
      <div className="newstext">
        <h4>Inscrivez-vous à la Newsletter</h4>
        <p>
          Recevez les mises à jour par e-mail sur notre dernière boutique et{" "}
          <span>offres spéciales</span>
        </p>
      </div>

      <form className="form" onSubmit={handleSubmit}>
        <input
          type="email"
          placeholder="Votre adresse e-mail"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
          style={{ backgroundColor: "#fff",  padding: "10px", borderRadius: "5px", border: "1px solid #ccc" }}
/>
        
        <button type="submit" className="normal">S'inscrire</button>
      </form>
    </section>

    <footer className="section-p1">
      <div className="col">
        <img className="logo" src="logo1.png" alt="" />
        <h4>Contact</h4>
        <p><strong>Adresse :</strong> Sfax</p>
        <p><strong>Téléphone :</strong> +216 75 257 666 / +216 22 758 758</p>
        <div className="follow">
          <h4>Suivez-nous :</h4>
          <div className="icon">
            <i><a href=""><img src="/assets/fb.png" alt="Facebook" /></a></i>
            <i><a href=""><img src="/assets/insta.jpg" alt="Instagram" /></a></i>
            <i><a href=""><img src="/assets/whatsup.png" alt="WhatsApp" /></a></i>
          </div>
        </div>
      </div>

      <div className="col">
        <h4>À propos</h4>
        <a href="about.html">À propos de nous</a><br />
        <a href="cart.html">Informations sur la livraison</a><br />
        <a href="about.html">Politique de confidentialité</a><br />
        <a href="about.html">Termes et conditions</a><br />
        <a href="contact.html">Contactez-nous</a><br />
      </div>

      <div className="col">
        <h4>Mon compte</h4>
        <a href="form.html">Se connecter</a><br />
        <a href="cart.html">Voir le panier</a><br />
        <a href="">Ma liste de souhaits</a><br />
        <a href="#">Suivre ma commande</a><br />
        <a href="contact.html">Aide</a><br />
      </div>

      <div className="col install">
        <h4>Installer l'application</h4>
        <p>Depuis l'App Store ou Google Play</p>
        <div className="row">
          <img src="/assets/googleplay.png" alt="Google Play Store" />
          <img src="/assets/appstore.png" alt="Apple App Store" />
        </div>
        <p>Passerelles de paiement sécurisées</p>
        <img src="/assets/pay.png" alt="Passerelles de paiement" />
      </div>
    </footer>
  </>
);
};
export default NewsletterFooter;

