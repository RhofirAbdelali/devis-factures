export const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

async function requete(chemin, options) {
  const reponse = await fetch(`${BASE}${chemin}`, options)
  if (!reponse.ok) {
    let message = `Erreur ${reponse.status}`
    try {
      const corps = await reponse.json()
      if (corps.message) message = corps.message
      else if (corps.errors && corps.errors[0]) message = corps.errors[0].defaultMessage
    } catch {
      /* corps vide */
    }
    throw new Error(message)
  }
  return reponse.status === 204 ? null : reponse.json()
}

const json = (methode, corps) => ({
  method: methode,
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(corps),
})

export const listerClients = () => requete('/clients')
export const creerClient = (client) => requete('/clients', json('POST', client))
export const supprimerClient = (id) => requete(`/clients/${id}`, { method: 'DELETE' })

export const listerDocuments = () => requete('/documents')
export const creerDocument = (doc) => requete('/documents', json('POST', doc))
export const changerStatut = (id, statut) => requete(`/documents/${id}/statut`, json('PATCH', { statut }))
export const transformerEnFacture = (id) => requete(`/documents/${id}/facture`, { method: 'POST' })
export const urlPdf = (id) => `${BASE}/documents/${id}/pdf`
