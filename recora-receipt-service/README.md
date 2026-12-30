# Recora Receipt Service

## Overview

Recora is a digital receipt management and spending analysis platform designed to help users organise their receipts, track purchases and understand their spending habits.

The Recora Receipt Service is a backend microservice responsible for processing, storing, retrieving and managing receipts. It provides a central source of purchase information for other Recora services, including Spending Insights and Ask AI.

## Planned Functionality

### Receipt Management

- Upload digital receipts in PDF format or scanned receipts in JPEG and PNG formats.
- Extract and validate receipt information, including merchant, purchase date, currency, purchased items, quantities, prices, discounts and total amount.
- Store extracted receipt information in a relational database.
- Detect duplicate receipts belonging to the same user.
- Store original receipt files when retention is requested.
- Retrieve, download and delete receipts.
- Ensure users can only access their own receipts.

### Receipt Search and Purchase History

- Retrieve receipts using receipt identifiers.
- Search purchased items using their original receipt descriptions.
- Filter receipts by merchant, category and purchase date range.
- Support pagination and sorting for efficient receipt retrieval.
- Retrieve historical purchase prices and discount information.

### Merchant and Category Management

- Identify merchants from uploaded receipts.
- Maintain merchant information without restricting users to predefined retailers.
- Categorise purchases to support spending analysis across groceries, clothing, electronics, dining, household goods and other categories.

### Integration with Other Recora Services

The Receipt Service is designed to provide authorised purchase information to other Recora microservices.

- Auth Service: Authentication and user identity.
- Insights Service: Spending summaries, trends and category-based analysis.
- AI Service: Receipt-based questions and purchase history analysis.

## Project Status

This service is currently under active development. The initial implementation focuses on establishing a reusable microservice foundation, followed by receipt processing, database persistence and REST API development.