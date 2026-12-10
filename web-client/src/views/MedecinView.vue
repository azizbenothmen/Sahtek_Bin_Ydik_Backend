<script setup>
// Vue Médecin — consomme le service GraphQL (dashboard) + les alertes temps réel.
// Le bouton "Simuler une alerte critique" joue le rôle du capteur IoT (capteur.py) :
// alerte CRITIQUE reçue en direct → orchestration (SOAP → REST → consolidation)
// → la fiche d'intervention enrichie s'affiche.
import { onMounted, onUnmounted, ref } from 'vue'
import { fetchPatients, fetchPatient, fetchFicheIntervention } from '../api/graphql.js'
import { subscribeToAlertes, simulerAlerteCritique } from '../api/alerts.js'

const listePatients = ref([])
const filtreService = ref('')
const filtreRisque = ref('')
const patientChoisi = ref(null)
const alertesLive = ref([])
const fiche = ref(null)
const chargementFiche = ref(false)

let desabonner = null

const formaterDate = (iso) => new Date(iso).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'medium' })

async function chargerListe() {
  listePatients.value = await fetchPatients({
    service: filtreService.value || undefined,
    niveauRisque: filtreRisque.value || undefined,
  })
}

async function choisirPatient(p) {
  patientChoisi.value = await fetchPatient(p.id)
}

async function onAlerte(alerte) {
  alertesLive.value.unshift(alerte)
  // L'orchestrateur lance le workflow, puis la fiche consolidée est récupérée via GraphQL
  chargementFiche.value = true
  fiche.value = await fetchFicheIntervention(alerte.id)
  chargementFiche.value = false
}

function declencherDemo() {
  fiche.value = null
  simulerAlerteCritique('P-0001')
}

onMounted(async () => {
  await chargerListe()
  desabonner = subscribeToAlertes(onAlerte)
})

onUnmounted(() => desabonner?.())
</script>

<template>
  <div>
    <h1>Dashboard Médecin</h1>
    <p class="sous-titre">Données consolidées du service GraphQL + alertes télémétrie en direct</p>

    <div v-if="chargementFiche" class="flash">⚠️ Alerte critique reçue — orchestration en cours (droits CNAM → rendez-vous d'urgence → consolidation)...</div>
    <div v-if="fiche" class="card fiche">
      <h2>🚨 Fiche d'intervention d'urgence <span class="badge critical">{{ fiche.id }}</span></h2>
      <table class="table">
        <tbody>
          <tr><th>Patient</th><td>{{ fiche.patient.prenom }} {{ fiche.patient.nom }} ({{ fiche.patient.id }}) — {{ fiche.patient.service }}</td></tr>
          <tr><th>Alerte</th><td><span class="badge critical">{{ fiche.alerte.type }}</span> {{ fiche.alerte.message }}</td></tr>
          <tr><th>Couverture assurance</th><td><span class="badge ok">Validée ✓ (SOAP/CNAM)</span> — taux {{ fiche.tauxRemboursement }}%</td></tr>
          <tr><th>Rendez-vous d'urgence</th><td>{{ fiche.rendezVousUrgence }} (créé via REST)</td></tr>
          <tr><th>Créée le</th><td>{{ formaterDate(fiche.creeLe) }}</td></tr>
        </tbody>
      </table>
    </div>

    <div class="grid grid-2">
      <div class="card">
        <h2>🔎 Patients</h2>
        <div style="display: flex; gap: 0.5rem; margin-bottom: 0.8rem">
          <select v-model="filtreService" @change="chargerListe">
            <option value="">Tous les services</option>
            <option>Cardiologie</option>
            <option>Pneumologie</option>
            <option>Endocrinologie</option>
          </select>
          <select v-model="filtreRisque" @change="chargerListe">
            <option value="">Tous risques</option>
            <option value="HIGH">HIGH</option>
            <option value="MEDIUM">MEDIUM</option>
            <option value="LOW">LOW</option>
          </select>
        </div>
        <div class="ligne" v-for="p in listePatients" :key="p.id" style="cursor: pointer" @click="choisirPatient(p)">
          <span>
            <strong>{{ p.prenom }} {{ p.nom }}</strong> <span class="muted">({{ p.id }})</span><br />
            <span class="muted">{{ p.service }} — {{ p.pathologie }}</span>
          </span>
          <span :class="'risque-' + p.niveauRisque">&#9679; {{ p.niveauRisque }}</span>
        </div>
        <p v-if="!listePatients.length" class="vide">Aucun patient ne correspond aux filtres.</p>
      </div>

      <div>
        <div class="card">
          <h2>📡 Alertes en direct <button class="btn danger" style="margin-left: auto" @click="declencherDemo">Simuler une alerte critique</button></h2>
          <p class="muted">En production : flux temps réel du capteur IoT (gRPC → orchestrateur → SSE).</p>
          <div v-for="a in alertesLive" :key="a.id" class="ligne">
            <span><span class="badge" :class="a.gravite === 'CRITICAL' ? 'critical' : 'warning'">{{ a.gravite }}</span> {{ a.message }}</span>
            <span class="muted">{{ formaterDate(a.date) }}</span>
          </div>
          <p v-if="!alertesLive.length" class="vide">En attente d'alertes...</p>
        </div>

        <div class="card" v-if="patientChoisi">
          <h2>🩺 {{ patientChoisi.prenom }} {{ patientChoisi.nom }} <span class="muted">({{ patientChoisi.age }} ans)</span></h2>

          <h3 style="font-size: 0.9rem">Dernières constantes vitales</h3>
          <table class="table">
            <thead>
              <tr><th>Heure</th><th>FC (bpm)</th><th>SpO2</th><th>T° (°C)</th></tr>
            </thead>
            <tbody>
              <tr v-for="(c, i) in patientChoisi.constantes" :key="i">
                <td>{{ formaterDate(c.date) }}</td>
                <td>{{ c.frequenceCardiaque }}</td>
                <td>{{ c.spo2 }}%</td>
                <td>{{ c.temperature }}</td>
              </tr>
            </tbody>
          </table>

          <h3 style="font-size: 0.9rem; margin-top: 1rem">Alertes récentes</h3>
          <div v-for="a in patientChoisi.alertes" :key="a.id" class="ligne">
            <span><span class="badge" :class="a.gravite === 'CRITICAL' ? 'critical' : 'warning'">{{ a.gravite }}</span> {{ a.message }}</span>
          </div>
          <p v-if="!patientChoisi.alertes.length" class="vide">Aucune alerte.</p>

          <h3 style="font-size: 0.9rem; margin-top: 1rem">Traitement en cours</h3>
          <ul class="muted" style="padding-left: 1.2rem">
            <li v-for="(t, i) in patientChoisi.traitements" :key="i">{{ t.medicament }} — {{ t.posologie }}</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>
