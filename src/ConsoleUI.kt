class ConsoleUI(private val service: ContactService) {

    fun showMainMenu() {
        println()
        println("=== КОНТАКТЫ ===")
        println("1. Все контакты")
        println("2. Добавить контакт")
        println("3. Поиск контакта")
        println("4. Управление группами")
        println("5. Экспорт группы")
        println("6. Импорт контактов")
        println("0. Выход")
        print("Выберите действие: ")
    }

    fun showAllContacts(contacts: List<Contact>) {
        if (contacts.isEmpty()) {
            println("Нет контактов.")
            return
        }
        contacts.forEach { c ->
            println("${c.id}. ${c.name} | ${c.phone} | ${c.email} | ${c.group}")
            if (c.notes.isNotBlank()) println("    ${c.notes}")
        }
    }

    fun addContactInteractive(contacts: List<Contact>, groups: List<ContactGroup>): Contact? {
        print("Имя: ")
        val name = readLine()?.trim() ?: ""
        if (name.isEmpty()) {
            println("Имя обязательно.")
            return null
        }

        var phone: String
        do {
            print("Телефон (например, +79161234567): ")
            phone = readLine()?.trim() ?: ""
            if (!service.isValidPhone(phone)) println("Некорректный формат телефона.")
        } while (!service.isValidPhone(phone))

        var email: String
        do {
            print("Email: ")
            email = readLine()?.trim() ?: ""
            if (!service.isValidEmail(email)) println("Некорректный email.")
        } while (!service.isValidEmail(email))

        val group = selectGroup(groups)
        print("Заметки (опционально): ")
        val notes = readLine()?.trim() ?: ""

        val id = (contacts.maxOfOrNull { it.id } ?: 0) + 1
        return Contact(id, name, phone, email, group, notes)
    }

    fun selectGroup(groups: List<ContactGroup>): String {
        if (groups.isEmpty()) {
            print("Группа (например, Друзья, Работа): ")
            return readLine()?.trim() ?: "Без группы"
        }
        println("Выберите группу:")
        groups.forEachIndexed { i, g -> println("${i + 1}. ${g.name} — ${g.description}") }
        println("${groups.size + 1}. Создать новую")
        print("Ваш выбор: ")
        val choice = readLine()?.trim()?.toIntOrNull()
        return when {
            choice == null -> "Без группы"
            choice in 1..groups.size -> groups[choice - 1].name
            choice == groups.size + 1 -> {
                print("Название новой группы: ")
                val name = readLine()?.trim() ?: ""
                if (name.isEmpty()) {
                    "Без группы"
                } else {
                    print("Описание: ")
                    val desc = readLine()?.trim() ?: ""
                    name
                }
            }
            else -> "Без группы"
        }
    }

    fun searchContactInteractive(contacts: List<Contact>) {
        println("Поиск по:")
        println("1. Имени")
        println("2. Телефону")
        println("3. Группе")
        print("Ваш выбор: ")
        val results = when (readLine()?.trim()) {
            "1" -> {
                print("Часть имени: ")
                service.searchByName(contacts, readLine()?.trim() ?: "")
            }
            "2" -> {
                print("Часть телефона: ")
                service.searchByPhone(contacts, readLine()?.trim() ?: "")
            }
            "3" -> {
                print("Группа: ")
                service.searchByGroup(contacts, readLine()?.trim() ?: "")
            }
            else -> {
                println("Отмена.")
                return
            }
        }
        if (results.isEmpty()) {
            println("Ничего не найдено.")
        } else {
            results.forEach { c ->
                println("${c.id}. ${c.name} | ${c.phone} | ${c.email} | ${c.group}")
                if (c.notes.isNotBlank()) println("    ${c.notes}")
            }
        }
    }

    fun manageGroupsInteractive(groups: MutableList<ContactGroup>) {
        while (true) {
            println()
            println("Управление группами:")
            println("1. Показать все группы")
            println("2. Добавить группу")
            println("3. Удалить группу")
            println("0. Назад")
            print("Выберите действие: ")
            when (val choice = readLine()?.trim()) {
                "1" -> {
                    if (groups.isEmpty()) {
                        println("Нет групп.")
                    } else {
                        groups.forEach { g -> println("${g.name} — ${g.description}") }
                    }
                }
                "2" -> {
                    print("Название: ")
                    val name = readLine()?.trim() ?: ""
                    if (name.isEmpty()) {
                        println("Название обязательно.")
                        continue
                    }
                    print("Описание: ")
                    val desc = readLine()?.trim() ?: ""
                    groups += ContactGroup(name, desc)
                    println("Группа добавлена.")
                }
                "3" -> {
                    if (groups.isEmpty()) {
                        println("Нет групп для удаления.")
                        continue
                    }
                    groups.forEachIndexed { i, g -> println("${i + 1}. ${g.name}") }
                    print("Номер группы для удаления: ")
                    val idx = readLine()?.trim()?.toIntOrNull()
                    if (idx != null && idx in 1..groups.size) {
                        val group = groups[idx - 1]
                        print("Удалить группу «${group.name}»? (y/n): ")
                        if (readLine()?.trim()?.lowercase() == "y") {
                            groups.removeAt(idx - 1)
                            println("Группа удалена.")
                        }
                    } else {
                        println("Некорректный номер.")
                    }
                }
                "0" -> break
                else -> println("Неизвестная команда.")
            }
        }
    }

    fun exportGroupInteractive(contacts: List<Contact>) {
        val groups = service.getGroups(contacts)
        if (groups.isEmpty()) {
            println("Нет групп.")
            return
        }
        println("Доступные группы:")
        groups.forEachIndexed { i, g -> println("${i + 1}. $g") }
        print("Выберите номер группы: ")
        val idx = readLine()?.trim()?.toIntOrNull()
        if (idx == null || idx !in 1..groups.size) {
            println("Некорректный выбор.")
            return
        }
        val groupName = groups[idx - 1]
        service.exportGroupToFile(groupName, contacts)
        val count = contacts.count { it.group == groupName }
        val fileName = "${groupName.replace(Regex("\\s+"), "_")}.txt"
        println("Экспортировано $count контактов в файл $fileName")
    }

    fun importContactsInteractive(fileName: String, currentMaxId: Int): List<Contact> {
        return service.importFromFile(fileName, currentMaxId)
    }
}