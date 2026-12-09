import { useState } from 'react'
import * as api from './api.js'

export default function Clients({ clients, onChange, onError }) {
  const [nom, setNom] = useState('')
  const [email, setEmail] = useState('')
  const [adresse, setAdresse] = useState('')

  async function ajouter(e) {
    e.preventDefault()
    try {
      await api.creerClient({ nom, email, adresse })
      setNom('')
      setEmail('')
      setAdresse('')
      onChange()
    } catch (err) {
      onError(err.message)
    }
  }

  async function retirer(id) {
    try {
      await api.supprimerClient(id)
      onChange()
    } catch (err) {
      onError(err.message)
    }
  }

  return (
    <section>
      <h2>Clients</h2>
      <form onSubmit={ajouter} className="ligne-form">
        <input aria-label="Nom du client" placeholder="Nom" value={nom} onChange={(e) => setNom(e.target.value)} />
        <input aria-label="Email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <input aria-label="Adresse" placeholder="Adresse" value={adresse} onChange={(e) => setAdresse(e.target.value)} />
        <button type="submit">Ajouter</button>
      </form>
      <table>
        <thead>
          <tr><th>Nom</th><th>Email</th><th>Adresse</th><th></th></tr>
        </thead>
        <tbody>
          {clients.map((c) => (
            <tr key={c.id}>
              <td>{c.nom}</td>
              <td>{c.email}</td>
              <td>{c.adresse}</td>
              <td><button className="secondaire" onClick={() => retirer(c.id)}>Supprimer</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
