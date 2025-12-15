import java.io.File

class ContactStorage {
    fun loadContacts(): MutableList<Contact> {
        val file = File("contacts.txt")
        if (!file.exists()) return mutableListOf()
        return file.readLines().mapNotNull { line ->
            try {
                val parts = line.split('|')
                if (parts.size != 6) return@mapNotNull null
                Contact(
                    id = parts[0].toInt(),
                    name = parts[1],
                    phone = parts[2],
                    email = parts[3],
                    group = parts[4],
                    notes = parts[5]
                )
            } catch (e: Exception) {
                null
            }
        }.toMutableList()
    }

    fun saveContacts(contacts: List<Contact>) {
        val lines = contacts.map { c ->
            "${c.id}|${c.name}|${c.phone}|${c.email}|${c.group}|${c.notes}"
        }
        File("contacts.txt").writeText(lines.joinToString("\n"))
    }

    fun loadGroups(): MutableList<ContactGroup> {
        val file = File("groups.txt")
        if (!file.exists()) return mutableListOf()
        return file.readLines().mapNotNull { line ->
            try {
                val parts = line.split('|')
                if (parts.size != 2) return@mapNotNull null
                ContactGroup(parts[0], parts[1])
            } catch (e: Exception) {
                null
            }
        }.toMutableList()
    }

    fun saveGroups(groups: List<ContactGroup>) {
        val lines = groups.map { g -> "${g.name}|${g.description}" }
        File("groups.txt").writeText(lines.joinToString("\n"))
    }
}