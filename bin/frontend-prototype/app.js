let applicants = [
	{
		id: 1,
		name: "Lord Bumsti",
		email: "bumsti@bumsti.com"
	},
	{
		id: 2,
		name: "Sax Six",
		email: "sax@six.com"
	}
];

let nextId = 3;

const table = document.querySelector("#applicant-table");
const form = document.querySelector("#applicant-form");
const search = document.querySelector("#search");


function renderApplicants(items)
{
    table.replaceChildren();

    items.forEach(applicant =>
    {
        const row = document.createElement("tr");

        const values = [
            applicant.id,
            applicant.name,
            applicant.email
        ];

        values.forEach(value =>
        {
            const cell = document.createElement("td");
            cell.textContent = String(value);
            row.appendChild(cell);
        });

        const button = document.createElement("button");
        button.textContent = "Delete";
        button.type = "button";
		button.className = "btn btn-danger btn-sm";
		button.setAttribute(
		    "aria-label",
		    `Delete applicant ${applicant.name}`
		);
        button.onclick = () => deleteApplicant(applicant.id);

        const actionCell = document.createElement("td");
        actionCell.appendChild(button);

        row.appendChild(actionCell);
        table.appendChild(row);
    });

    const applicantsCount = document.querySelector("#applicants-count");
    applicantsCount.textContent = applicants.length;
}

function deleteApplicant(id)
{
	applicants = applicants.filter((applicant) => applicant.id !== id);
	refreshApplicants();
}

form.addEventListener("submit", event =>
	{
		event.preventDefault();
		const data = new FormData(form);
		const name = String(data.get("name")).trim();
		const email = String(data.get("email")).trim();
		
		if(!name || !email)
		{
			return;
		}
		
		applicants.push({id: nextId++, name: name, email: email});
		
		refreshApplicants();
		form.reset();
	}
)

function refreshApplicants()
{
    const searchText = search.value
        .trim()
        .toLowerCase();

    const filteredApplicants = applicants.filter(
        applicant =>
            applicant.name.toLowerCase()
                .includes(searchText)
            ||
            applicant.email.toLowerCase()
                .includes(searchText)
    );

    renderApplicants(filteredApplicants);
}

search.addEventListener(
    "input",
    refreshApplicants
);

refreshApplicants();