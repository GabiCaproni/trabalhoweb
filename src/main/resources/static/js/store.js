const API = "/api";

// ========================================
// HTTP REQUESTS
// ========================================

async function request(path, method = "GET", body = null) {

    const options = {
        method,
        headers: {
            "Accept": "application/json"
        }
    };

    if (body !== null) {

        options.headers["Content-Type"] =
            "application/json";

        options.body = JSON.stringify(body);
    }

    const response = await fetch(
        API + path,
        options
    );

    if (!response.ok) {

        let error;

        try {
            error = await response.json();
        } catch {
            error = {
                status: response.status,
                message: `HTTP error ${response.status}`,
                errors: []
            };
        }

        throw {
            status: response.status,
            message: error.message || "Request failed",
            errors: error.errors || []
        };
    }

    if (response.status === 204) {
        return null;
    }

    return await response.json();
}


// ========================================
// INITIALIZATION
// ========================================

// Verifica se a API está acessível. O seed é carregado pelo servidor.
export async function initializeStore() {

    await getCountries();
}


// ========================================
// AUTHORS
// ========================================

export async function getAuthors() {

    return request("/authors");
}

export async function saveAuthor(author) {

    if (author.id == null) {

        return request(
            "/authors",
            "POST",
            author
        );
    }

    return request(
        `/authors/${author.id}`,
        "PUT",
        author
    );
}

export async function deleteAuthor(id) {

    await request(
        `/authors/${id}`,
        "DELETE"
    );

    return true;
}


// ========================================
// BOOKS
// ========================================

export async function getBooks() {

    return request("/books");
}

export async function saveBook(book) {

    return request(
        "/books",
        "POST",
        book
    );
}

export async function updateBook(id, book) {

    return request(
        `/books/${id}`,
        "PUT",
        book
    );
}

export async function deleteBook(id) {

    const readings = await request(
        `/books/${id}/readings`
    );

    await request(
        `/books/${id}`,
        "DELETE"
    );

    return readings.length;
}


// ========================================
// READINGS
// ========================================

export async function getReadings() {

    return request("/readings");
}

export async function saveReading(reading) {

    if (reading.id == null) {

        return request(
            `/books/${reading.bookId}/readings`,
            "POST",
            reading
        );
    }

    return request(
        `/readings/${reading.id}`,
        "PUT",
        reading
    );
}

export async function deleteReading(id) {

    await request(
        `/readings/${id}`,
        "DELETE"
    );

    return true;
}


// ========================================
// COUNTRIES
// ========================================

export async function getCountries() {

    return request("/countries");
}


// ========================================
// THEMES
// ========================================

export async function getThemes() {

    return request("/themes");
}

export async function saveTheme(name) {

    return request(
        "/themes",
        "POST",
        { name: name.trim() }
    );
}


// ========================================
// BOOK WITH FIRST READING
// ========================================

export async function createBookWithReading(
        book, firstReading) {

    const result = await request(
        "/books/with-reading",
        "POST",
        {
            book: book,
            firstReading: firstReading ?? null
        }
    );

    return {
        book: result.book,
        reading: result.firstReading
    };
}


// ========================================
// BACKUP
// ========================================

async function getAllData() {

    const [
        countries,
        authors,
        themes,
        books,
        readings
    ] = await Promise.all([
        getCountries(),
        getAuthors(),
        getThemes(),
        getBooks(),
        getReadings()
    ]);

    return {
        countries,
        authors,
        themes,
        books,
        readings
    };
}

export async function getDataBackup() {

    const data = await getAllData();

    return JSON.stringify(data, null, 2);
}


// ========================================
// RESET DATA
// ========================================

export async function resetToSeed() {

    await request(
        "/reset",
        "POST"
    );

    return getAllData();
}