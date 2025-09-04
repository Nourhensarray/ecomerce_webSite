import React, { useEffect, useState } from 'react';


const Blog = () => {
  const styles = {
    pageHeader: {
      padding: "50px",
      fontSize: "40px",
      width: "100%",
      height: "40vh",
      textAlign: "center",
      color: "white",
      backgroundImage: `url('/assets/header1.jpg')`,
      backgroundSize: "cover",
      backgroundPosition: "center",
      backgroundRepeat: "no-repeat",
    },
  };

  const [blogs, setBlogs] = useState([]);

  useEffect(() => {
    fetch('http://localhost:8080/api/blogs') // or use a Vite proxy
      .then(response => {
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        return response.json();
      })
      .then(data => {
        console.log("Fetched blogs:", data);
        setBlogs(Array.isArray(data) ? data : []); // ensure it's an array
      })
      .catch(error => console.error("Error fetching blogs:", error));
  }, []);

  return (
  <>
    <section id="page-header" className="blog-header" style={styles.pageHeader}>
      <h2 style={{ color: "orange" }}># En savoir plus</h2>
      <p style={{ color: "orange" }}>Économisez plus avec des coupons & jusqu’à -70% !</p>
    </section>

    <section id="blog">
      <h2>Blogs</h2>
      {blogs.length === 0 ? (
        <p>Aucun blog trouvé</p>
      ) : (
        blogs.map(blog => (
          <div key={blog.idb} className="blog-box">
            <div className="blog-img">
              <img src={`/assets/${blog.img}`} alt={blog.title} />
            </div>
            <div className="blog-content">
              <h1>{blog.date}</h1>
              <h3>{blog.title}</h3>
              <p>{blog.descr}</p>
              <a href={blog.lien} target="_blank" rel="noopener noreferrer">
                Lire la suite
              </a>
            </div>
          </div>
        ))
      )}
    </section>
  </>
);
};

export default Blog;
