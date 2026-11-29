export default function Pendiente({ titulo, historia }) {
  return (
    <section className="tarjeta">
      <h2>{titulo}</h2>
      <p className="secundario">Esta pantalla se conecta cuando se integre {historia}.</p>
    </section>
  )
}
