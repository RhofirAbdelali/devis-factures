import { useCallback, useEffect, useState } from 'react'
import * as api from './api.js'
import Clients from './Clients.jsx'
import Documents from './Documents.jsx'
import NouveauDocument from './NouveauDocument.jsx'

export default function App() {
  const [onglet, setOnglet] = useState('documents')
  const [clients, setClients] = useState([])
  const [documents, setDocuments] = useState([])
  const [erreur, setErreur] = useState('')

  const charger = useCallback(async () => {
    try {
      const [c, d] = await Promise.all([api.listerClients(), api.listerDocuments()])
      setClients(c)
      setDocuments(d)
      setErreur('')
    } catch {
      setErreur("Impossible de joindre l'API.")
    }
  }, [])

  useEffect(() => {
    charger()
  }, [charger])

  return (
    <main className="app">
      <h1>Devis et factures</h1>
      <nav>
        <button className={onglet === 'documents' ? 'actif' : 'secondaire'} onClick={() => setOnglet('documents')}>
          Documents
        </button>
        <button className={onglet === 'clients' ? 'actif' : 'secondaire'} onClick={() => setOnglet('clients')}>
          Clients
        </button>
      </nav>
      {erreur && <p role="alert">{erreur}</p>}
      {onglet === 'documents' ? (
        <>
          <Documents documents={documents} onChange={charger} onError={setErreur} />
          <NouveauDocument clients={clients} onCree={charger} onError={setErreur} />
        </>
      ) : (
        <Clients clients={clients} onChange={charger} onError={setErreur} />
      )}
    </main>
  )
}
