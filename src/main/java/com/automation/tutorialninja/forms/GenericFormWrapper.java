package com.automation.tutorialninja.forms;

public final class GenericFormWrapper<F extends BaseForm> {
    private final F form;
    public GenericFormWrapper(F form) { this.form = form; }
    public F getForm() { return form; }
}
