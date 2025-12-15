fun main() {
    val storage = ContactStorage()
    val service = ContactService()
    val ui = ConsoleUI(service)

    val contacts = storage.loadContacts()
    val groups = storage.loadGroups()

    while (true) {
        ui.showMainMenu()
        when (val choice = readLine()?.trim()) {
            "1" -> ui.showAllContacts(contacts)
            "2" -> {
                val contact = ui.addContactInteractive(contacts, groups)
                if (contact != null) {
                    contacts += contact
                    println("Контакт добавлен.")
                }
            }
            "3" -> ui.searchContactInteractive(contacts)
            "4" -> ui.manageGroupsInteractive(groups)
            "5" -> ui.exportGroupInteractive(contacts)
            "6" -> {
                print("Имя файла для импорта: ")
                val fileName = readLine()?.trim() ?: ""
                if (fileName.isNotEmpty()) {
                    val imported = ui.importContactsInteractive(fileName, contacts.maxOfOrNull { it.id } ?: 0)
                    contacts.addAll(imported)
                    println("Импортировано ${imported.size} контактов.")
                }
            }
            "0" -> {
                storage.saveContacts(contacts)
                storage.saveGroups(groups)
                println("Данные сохранены. До свидания!")
                break
            }
            else -> println("Неизвестная команда.")
        }
    }
}