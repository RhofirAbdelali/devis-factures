import { render, screen, fireEvent, waitFor, cleanup } from '@testing-library/react'
import { describe, it, expect, vi, beforeEach } from 'vitest'
import App from './App.jsx'

const clients = [{ id: 1, nom: 'Client Test', email: '', adresse: '' }]
const documents = [
  {
    id: 1, numero: 'DEV-2026-0001', type: 'DEVIS', statut: 'ACCEPTE', date: '2026-12-09',
    client: clients[0], totalHt: 200, totalTva: 40, totalTtc: 240, lignes: [],
  },
]

function fauxFetch(url) {
  const donnees = url.endsWith('/clients') ? clients : documents
  return Promise.resolve({ ok: true, status: 200, json: async () => donnees })
}

describe('App', () => {
  beforeEach(() => {
    cleanup()
    vi.restoreAllMocks()
  })

  it('affiche les documents avec leurs totaux', async () => {
    vi.stubGlobal('fetch', vi.fn(fauxFetch))
    render(<App />)
    expect(await screen.findByText('DEV-2026-0001')).toBeInTheDocument()
    expect(screen.getByText(/240,00/)).toBeInTheDocument()
    expect(screen.getByText('Créer la facture')).toBeInTheDocument()
  })

  it('met à jour les totaux du formulaire', async () => {
    vi.stubGlobal('fetch', vi.fn(fauxFetch))
    render(<App />)
    await screen.findByText('DEV-2026-0001')
    fireEvent.change(screen.getByLabelText('Quantité 1'), { target: { value: '2' } })
    fireEvent.change(screen.getByLabelText('Prix HT 1'), { target: { value: '100' } })
    await waitFor(() => expect(screen.getByTestId('totaux')).toHaveTextContent(/TTC 240,00/))
  })

  it("affiche une erreur si l'API est injoignable", async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('réseau')))
    render(<App />)
    await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent("Impossible de joindre l'API."))
  })
})
