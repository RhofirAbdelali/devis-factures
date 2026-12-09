import * as api from './api.js'
import { euros } from './totaux.js'

const STATUTS = ['BROUILLON', 'ENVOYE', 'ACCEPTE', 'REFUSE', 'PAYE']
const LIBELLES = { BROUILLON: 'Brouillon', ENVOYE: 'Envoyé', ACCEPTE: 'Accepté', REFUSE: 'Refusé', PAYE: 'Payé' }

export default function Documents({ documents, onChange, onError }) {
  async function statut(id, valeur) {
    try {
      await api.changerStatut(id, valeur)
      onChange()
    } catch (err) {
      onError(err.message)
    }
  }

  async function facturer(id) {
    try {
      await api.transformerEnFacture(id)
      onChange()
    } catch (err) {
      onError(err.message)
    }
  }

  return (
    <section>
      <h2>Documents</h2>
      <table>
        <thead>
          <tr><th>Numéro</th><th>Client</th><th>Date</th><th>Total HT</th><th>Total TTC</th><th>Statut</th><th></th></tr>
        </thead>
        <tbody>
          {documents.map((d) => (
            <tr key={d.id}>
              <td>{d.numero}</td>
              <td>{d.client.nom}</td>
              <td>{d.date}</td>
              <td>{euros(d.totalHt)}</td>
              <td>{euros(d.totalTtc)}</td>
              <td>
                <select aria-label={`Statut ${d.numero}`} value={d.statut} onChange={(e) => statut(d.id, e.target.value)}>
                  {STATUTS.map((s) => (
                    <option key={s} value={s}>{LIBELLES[s]}</option>
                  ))}
                </select>
              </td>
              <td className="actions">
                <a href={api.urlPdf(d.id)} target="_blank" rel="noreferrer">PDF</a>
                {d.type === 'DEVIS' && d.statut === 'ACCEPTE' && (
                  <button className="secondaire" onClick={() => facturer(d.id)}>Créer la facture</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {documents.length === 0 && <p className="vide">Aucun document pour le moment.</p>}
    </section>
  )
}
