import kotlin.text.Regex

class ContactService {

    fun isValidPhone(phone: String): Boolean {
        if (phone.isBlank()) return false
        val digits = phone.replace(Regex("[^\\d]"), "")
        return digits.length in 10..15 && phone.matches(Regex("""^\+?[\d\-\(\) ]{10,}$"""))
    }

    fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        val pattern = """^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,6}$""".toRegex()
        return email.matches(pattern)
    }

    fun findById(contacts: List<Contact>, id: Int): Contact? =
        contacts.find { it.id == id }

    fun searchByName(contacts: List<Contact>, query: String): List<Contact> =
        contacts.filter { it.name.contains(query, ignoreCase = true) }

    fun searchByPhone(contacts: List<Contact>, query: String): List<Contact> =
        contacts.filter { it.phone.contains(query, ignoreCase = true) }

    fun searchByGroup(contacts: List<Contact>, group: String): List<Contact> =
        contacts.filter { it.group.equals(group, ignoreCase = true) }

    fun getGroups(contacts: List<Contact>): List<String> =
        contacts.map { it.group }.distinct()

    fun exportGroupToFile(groupName: String, contacts: List<Contact>) {
        val groupContacts = contacts.filter { it.group == groupName }
        if (groupContacts.isEmpty()) return
        val fileName = "${groupName.replace(Regex("\\s+"), "_")}.txt"
        val lines = groupContacts.map { c ->
            "${c.name}|${c.phone}|${c.email}|${c.notes}"
        }
        java.io.File(fileName).writeText(lines.joinToString("\n"))
    }

    fun importFromFile(fileName: String, currentMaxId: Int): List<Contact> {
        val file = java.io.File(fileName)
        if (!file.exists()) return emptyList()
        val result = mutableListOf<Contact>()
        var id = currentMaxId + 1
        file.readLines().forEach { line ->
            try {
                val parts = line.split('|')
                if (parts.size < 3) return@forEach
                val name = parts[0].trim()
                val phone = parts[1].trim()
                val email = parts[2].trim()
                if (name.isEmpty() || !isValidPhone(phone) || !isValidEmail(email)) return@forEach
                val notes = if (parts.size > 3) parts[3].trim() else ""
                result += Contact(id, name, phone, email, "Импорт", notes)
                id++
            } catch (e: Exception) {
                // skip invalid lines
            }
        }
        return result
    }
}