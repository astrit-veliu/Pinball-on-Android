# Layers and who may depend on whom

    ui  ──►  domain  ◄──  data
     └────────  di (wires everything)  ────────┘

domain  pure Kotlin: model, contract (interfaces), repository (interfaces), usecase. No Android.
data    implements domain contracts: SharedPrefs, HTTP, SDL/JNI bridge, MediaPlayer, Firebase.
ui      Compose + ViewModels. Talks to domain only (never to data). Composables see CabinetActions,
        not a ViewModel.
di      Hilt modules + AppStartup (the only place that knows both sides).

Rule of thumb when adding code: business decision -> a use case; platform detail -> data
implementation of a domain contract; drawing/state holding -> ui.
