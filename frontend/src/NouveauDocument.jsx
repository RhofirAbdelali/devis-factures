import { useState } from 'react'
import * as api from './api.js'
import { totaux, euros } from './totaux.js'

const ligneVide = () => ({ description: '', quantite: 1, prixUnitaireHt: 0, tauxTva: 20 })

export default function NouveauDocument({ clients, onCree, onError }) {
  const [type, setType] = useState('DEVIS')
  const [clientId, setClientId] = useState('')
  const [lignes, setLignes] = useState([ligneVide()])

  const t = totaux(lignes)

  function modifier(index, champ, valeur) {
    setLignes(lignes.map((l, i) => (i === index ? { ...l, [champ]: valeur } : l)))
  }

  async function envoyer(e) {
    e.preventDefault()
    try {
      await api.creerDocument({
        type,
        clientId: Number(clientId),
        lignes: lignes.map((l) => ({
          ...l,
          quantite: Number(l.quantite),
          prixUnitaireHt: Number(l.prixUnitaireHt),
          tauxTva: Number(l.tauxTva),
        })),
      })
      setLignes([ligneVide()])
      onCree()
    } catch (err) {
      onError(err.message)
    }
  }

  return (
    <form onSubmit={envoyer} className="carte">
      <h2>Nouveau document</h2>
      <div className="ligne-form">
        <select aria-label="Type" value={type} onChange={(e) => setType(e.target.value)}>
          <option value="DEVIS">Devis</option>
          <option value="FACTURE">Facture</option>
        </select>
        <select aria-label="Client" value={clientId} onChange={(e) => setClientId(e.target.value)} required>
          <option value="">Choisir un client</option>
          {clients.map((c) => (
            <option key={c.id} value={c.id}>{c.nom}</option>
          ))}
        </select>
      </div>
      {lignes.map((l, i) => (
        <div className="ligne-form" key={i}>
          <input aria-label={`Description ${i + 1}`} placeholder="Description" value={l.description}
            onChange={(e) => modifier(i, 'description', e.target.value)} />
          <input aria-label={`Quantité ${i + 1}`} type="number" min="0" step="0.01" value={l.quantite}
            onChange={(e) => modifier(i, 'quantite', e.target.value)} />
          <input aria-label={`Prix HT ${i + 1}`} type="number" min="0" step="0.01" value={l.prixUnitaireHt}
            onChange={(e) => modifier(i, 'prixUnitaireHt', e.target.value)} />
          <input aria-label={`TVA ${i + 1}`} type="number" min="0" step="0.1" value={l.tauxTva}
            onChange={(e) => modifier(i, 'tauxTva', e.target.value)} />
          <button type="button" className="secondaire" onClick={() => setLignes(lignes.filter((_, k) => k !== i))}
            disabled={lignes.length === 1}>Retirer</button>
        </div>
      ))}
      <button type="button" className="secondaire" onClick={() => setLignes([...lignes, ligneVide()])}>
        Ajouter une ligne
      </button>
      <p className="totaux" data-testid="totaux">
        Total HT {euros(t.ht)} · TVA {euros(t.tva)} · <strong>TTC {euros(t.ttc)}</strong>
      </p>
      <button type="submit">Créer</button>
    </form>
  )
}
