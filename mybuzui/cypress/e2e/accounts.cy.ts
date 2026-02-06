describe('Account Management', () => {
  beforeEach(() => {
    cy.login('test@example.com', 'password');
  });

  it('should display accounts list', () => {
    cy.visit('/accounts');
    cy.get('[data-cy=accounts-table]').should('be.visible');
  });

  it('should create a new account', () => {
    cy.visit('/accounts');
    cy.get('[data-cy=create-account-btn]').click();
    cy.get('[data-cy=account-name-input]').type('Test Account');
    cy.get('[data-cy=account-website-input]').type('https://test.com');
    cy.get('[data-cy=account-email-input]').type('test@example.com');
    cy.get('[data-cy=save-btn]').click();
    cy.contains('Test Account').should('be.visible');
  });

  it('should edit an account', () => {
    cy.visit('/accounts');
    cy.get('[data-cy=accounts-table]').first().click();
    cy.get('[data-cy=edit-btn]').click();
    cy.get('[data-cy=account-name-input]').clear().type('Updated Account');
    cy.get('[data-cy=save-btn]').click();
    cy.contains('Updated Account').should('be.visible');
  });

  it('should delete an account', () => {
    cy.visit('/accounts');
    cy.get('[data-cy=accounts-table]').first().click();
    cy.get('[data-cy=delete-btn]').click();
    cy.get('[data-cy=confirm-delete-btn]').click();
    cy.contains('Account deleted').should('be.visible');
  });
});

