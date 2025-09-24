import React, { useState } from "react";
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';


export default function Contact() {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    subject: '',
    message: '',
    rating: 0,
  });
  

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleRatingChange = (newRating) => {
    setFormData(prev => ({ ...prev, rating: newRating }));
  };

  const handleSubmit = async (e) => {
  e.preventDefault();
  if (formData.rating === 0) {
    toast.error("Veuillez sélectionner une note avant de soumettre."); // toast au lieu d'alert
    return;
  }

  try {
    const response = await fetch('http://localhost:8080/api/contact', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(formData)
    });

    if (response.ok) {
      const message = await response.text();
      toast.success(message); // toast succès
      setFormData({ name:'', email:'', subject:'', message:'', rating:0 }); // reset form si besoin
    } else {
      const errorText = await response.text();
      toast.error("Erreur : " + errorText);
    }

  } catch (error) {
    toast.error("Erreur lors de l’envoi : " + error.message);
  }
};


  return (
    <>
      

      <section id="page-header" className="contact-header">
        <h2># Parlons-en</h2>
        <p>Nous aimons avoir de vos nouvelles !</p>
      </section>

      <section id="contact-details" className="section-p1" style={{ backgroundColor: '#f9f9f9', padding: '40px 20px', borderRadius: '10px' }}>
  <div className="details" style={{ maxWidth: '600px', margin: '0 auto', textAlign: 'left', fontFamily: 'Arial, sans-serif', color: '#333' }}>
    <span style={{ fontSize: '20px', fontWeight: '600', color: '#C00D6C', textTransform: 'uppercase', letterSpacing: '1px' }}>
      PRENEZ CONTACT
    </span>
    <h2 style={{ fontSize: '28px', fontWeight: '700', margin: '10px 0 20px', lineHeight: '1.3' }}>
      Visitez l’une de nos agences ou contactez-nous dès aujourd’hui
    </h2>
    <h3 style={{ fontSize: '20px', fontWeight: '600', marginBottom: '15px', color: '#C00D6C' }}>
      Siège Social
    </h3>
    <ul style={{ listStyle: 'none', padding: 0, margin: 0 }}>
      <li style={{ display: 'flex', alignItems: 'center', marginBottom: '12px', gap: '10px' }}>
        <i className="fal fa-map" style={{ color: '#C00D6C', fontSize: '18px' }}></i>
        <p style={{ margin: 0, fontSize: '16px' }}>Sfax Sakiet Ezzit Cité Ons</p>
      </li>
      <li style={{ display: 'flex', alignItems: 'center', marginBottom: '12px', gap: '10px' }}>
        <i className="far fa-envelope" style={{ color: '#C00D6C', fontSize: '18px' }}></i>
        <p style={{ margin: 0, fontSize: '16px' }}>e-buy@gmail.com</p>
      </li>
      <li style={{ display: 'flex', alignItems: 'center', marginBottom: '12px', gap: '10px' }}>
        <i className="far fa-clock" style={{ color: '#C00D6C', fontSize: '18px' }}></i>
        <p style={{ margin: 0, fontSize: '16px' }}>Du lundi au samedi de 9h à 17h</p>
      </li>
      <li style={{ display: 'flex', alignItems: 'center', marginBottom: '12px', gap: '10px' }}>
        <i className="fas fa-phone-alt" style={{ color: '#C00D6C', fontSize: '18px' }}></i>
        <p style={{ margin: 0, fontSize: '16px' }}>+216 75 257 666 / +216 22 758 758</p>
      </li>
    </ul>
  </div>

        <div className="map">
          <iframe
            title="map"
            src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d26199.302529131484!2d10.751237849999999!3d34.8332845!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x1301d178960275ed%3A0x6c5e4825a638cdc7!2sCit%C3%A9%20Ons%2C%20Sakiet%20Ezzit!5e0!3m2!1sfr!2stn!4v1713368241290!5m2!1sfr!2stn"
            width="600"
            height="450"
            style={{ border: 0 }}
            allowFullScreen
            loading="lazy"
            referrerPolicy="no-referrer-when-downgrade"
          ></iframe>
        </div>
      </section>

      <section id="form-details">
        <form onSubmit={handleSubmit}>
          <span>Laissez un message</span>
          <h2>Nous aimons avoir de vos nouvelles</h2>
          <input type="text" name="name" placeholder="Votre nom" onChange={handleChange} style={{ backgroundColor: '#fff', color: '#000', padding: '10px', marginBottom: '10px', borderRadius: '5px', border: '1px solid #ccc' }}/>
          <input type="email" name="email" placeholder="E-mail" onChange={handleChange} style={{ backgroundColor: '#fff', color: '#000', padding: '10px', marginBottom: '10px', borderRadius: '5px', border: '1px solid #ccc' }}/>
          <input type="text" name="subject" placeholder="Sujet" onChange={handleChange} style={{ backgroundColor: '#fff', color: '#000', padding: '10px', marginBottom: '10px', borderRadius: '5px', border: '1px solid #ccc' }}/>
          <textarea name="message" placeholder="Votre message" onChange={handleChange}style={{ backgroundColor: '#fff', color: '#000', padding: '10px', marginBottom: '10px', borderRadius: '5px', border: '1px solid #ccc' }}></textarea>

          <p style={{ marginTop: '10px' }}>Comment évalueriez-vous votre expérience sur notre site&nbsp;?</p>
          <div className="star-rating" style={{ margin: '10px 0' }}>
            {[1, 2, 3, 4, 5].map((star) => (
              <span
                key={star}
                onClick={() => handleRatingChange(star)}
                style={{
                  fontSize: '24px',
                  color: star <= formData.rating ? 'gold' : 'gray',
                  cursor: 'pointer',
                  marginRight: '5px'
                }}
              >
                ★
              </span>
            ))}
          </div>

          <button className="normal" type="submit">Envoyer</button>
        </form>

        <div className="people">
          <img src="/assets/aya.png" alt="Ben Salem Aya" />
          <p>
            <span>Ben Salem Aya</span>
            <br />
            Étudiante en ingénierie à l'ISIMS
            <br />
            Téléphone : +216 97 854 263
            <br />
            Email : ayab4800@gmail.com
          </p>
          <img src="/assets/nourhen.jpg" alt="Nourhen Sarray" />
          <p>
            <span>Nourhen Sarray</span>
            <br />
            Étudiante en ingénierie à l'ISIMS
            <br />
            Téléphone : +216 26 648 004
            <br />
            Email : nourhen2021sarray@gmail.com
          </p>
        </div>
      </section>
    </>
  );
}
