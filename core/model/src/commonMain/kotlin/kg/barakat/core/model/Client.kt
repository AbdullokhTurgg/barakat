package kg.barakat.core.model

data class Client(val id: String, val name: String, val phone: String?)

data class NewClient(val name: String, val phone: String?, val note: String?)
