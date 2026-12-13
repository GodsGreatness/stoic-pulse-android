package com.stoicpulse.app.data.local

import com.stoicpulse.app.data.local.entity.QuoteEntity

/**
 * Curated, deduplicated catalog of 45 classical and modern philosophy quotes
 * evolved from the original Okapp Java repository and organized into thematic schools.
 */
object QuoteSeedData {

    const val CATEGORY_ALL = "All"
    const val CATEGORY_STOICISM = "Stoicism"
    const val CATEGORY_CLASSICAL_GREEK = "Classical Greek"
    const val CATEGORY_EASTERN_WISDOM = "Eastern Wisdom"
    const val CATEGORY_STRATEGY = "Strategy"
    const val CATEGORY_EXISTENTIAL = "Existential & Poetic"

    val CATEGORIES = listOf(
        CATEGORY_ALL,
        CATEGORY_STOICISM,
        CATEGORY_CLASSICAL_GREEK,
        CATEGORY_EASTERN_WISDOM,
        CATEGORY_STRATEGY,
        CATEGORY_EXISTENTIAL,
    )

    fun initialQuotes(): List<QuoteEntity> = listOf(
        // Classical Greek (9)
        QuoteEntity(text = "The unexamined life is not worth living.", author = "Plato", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "Courage is knowing what not to fear.", author = "Plato", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "Opinion is the medium between knowledge and ignorance.", author = "Plato", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "Wisdom begins in wonder.", author = "Socrates", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "To find yourself, think for yourself.", author = "Socrates", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "I know that I am intelligent because I know that I know nothing.", author = "Socrates", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "We are what we repeatedly do. Excellence, then, is not an act, but a habit.", author = "Aristotle", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "Knowing yourself is the beginning of all wisdom.", author = "Aristotle", category = CATEGORY_CLASSICAL_GREEK),
        QuoteEntity(text = "Happiness depends upon ourselves.", author = "Aristotle", category = CATEGORY_CLASSICAL_GREEK),

        // Stoicism (15)
        QuoteEntity(text = "You have power over your mind - not outside events.", author = "Marcus Aurelius", category = CATEGORY_STOICISM),
        QuoteEntity(text = "The happiness of your life depends upon the quality of your thoughts.", author = "Marcus Aurelius", category = CATEGORY_STOICISM),
        QuoteEntity(text = "Waste no more time arguing what a good man should be. Be one.", author = "Marcus Aurelius", category = CATEGORY_STOICISM),
        QuoteEntity(text = "It's not what happens to you, but how you react to it that matters.", author = "Epictetus", category = CATEGORY_STOICISM),
        QuoteEntity(text = "We suffer more often in imagination than in reality.", author = "Epictetus", category = CATEGORY_STOICISM),
        QuoteEntity(text = "No man is free who is not master of himself.", author = "Epictetus", category = CATEGORY_STOICISM),
        QuoteEntity(text = "Luck is what happens when preparation meets opportunity.", author = "Seneca", category = CATEGORY_STOICISM),
        QuoteEntity(text = "Difficulties strengthen the mind, as labor does the body.", author = "Seneca", category = CATEGORY_STOICISM),
        QuoteEntity(text = "Begin at once to live, and count each separate day as a separate life.", author = "Seneca", category = CATEGORY_STOICISM),
        QuoteEntity(text = "Man conquers the world by conquering himself.", author = "Zeno of Citium", category = CATEGORY_STOICISM),
        QuoteEntity(text = "Well-being is attained by little and little, and nevertheless is no little thing itself.", author = "Zeno of Citium", category = CATEGORY_STOICISM),
        QuoteEntity(text = "No evil is honorable: but death is honorable; therefore death is not evil.", author = "Zeno of Citium", category = CATEGORY_STOICISM),
        QuoteEntity(text = "Gratitude is not only the greatest of virtues but the parent of all others.", author = "Cicero", category = CATEGORY_STOICISM),
        QuoteEntity(text = "If you have a garden and a library, you have everything you need.", author = "Cicero", category = CATEGORY_STOICISM),
        QuoteEntity(text = "The life of the dead is placed in the memory of the living.", author = "Cicero", category = CATEGORY_STOICISM),

        // Eastern Wisdom (6)
        QuoteEntity(text = "It does not matter how slowly you go as long as you do not stop.", author = "Confucius", category = CATEGORY_EASTERN_WISDOM),
        QuoteEntity(text = "Our greatest glory is not in never falling, but in rising every time we fall.", author = "Confucius", category = CATEGORY_EASTERN_WISDOM),
        QuoteEntity(text = "Respect yourself and others will respect you.", author = "Confucius", category = CATEGORY_EASTERN_WISDOM),
        QuoteEntity(text = "A journey of a thousand miles begins with a single step.", author = "Lao Tzu", category = CATEGORY_EASTERN_WISDOM),
        QuoteEntity(text = "He who conquers others is strong; he who conquers himself is mighty.", author = "Lao Tzu", category = CATEGORY_EASTERN_WISDOM),
        QuoteEntity(text = "Knowing others is intelligence; knowing yourself is true wisdom.", author = "Lao Tzu", category = CATEGORY_EASTERN_WISDOM),

        // Strategy & Discipline (6)
        QuoteEntity(text = "In the midst of chaos, there is also opportunity.", author = "Sun Tzu", category = CATEGORY_STRATEGY),
        QuoteEntity(text = "Know yourself and you will win all battles.", author = "Sun Tzu", category = CATEGORY_STRATEGY),
        QuoteEntity(text = "Victorious warriors win first and then go to war, while defeated warriors go to war first and then seek to win.", author = "Sun Tzu", category = CATEGORY_STRATEGY),
        QuoteEntity(text = "Do not say a little in many words but a great deal in few.", author = "Pythagoras", category = CATEGORY_STRATEGY),
        QuoteEntity(text = "Rest satisfied with doing well, and leave others to talk of you as they please.", author = "Pythagoras", category = CATEGORY_STRATEGY),
        QuoteEntity(text = "Above all things, respect yourself.", author = "Pythagoras", category = CATEGORY_STRATEGY),

        // Existential & Poetic (9)
        QuoteEntity(text = "There is nothing permanent except change.", author = "Heraclitus", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "Character is destiny.", author = "Heraclitus", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "No man ever steps in the same river twice.", author = "Heraclitus", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "What you seek is seeking you.", author = "Rumi", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "Don't grieve. Anything you lose comes round in another form.", author = "Rumi", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "Raise your words, not voice. It is rain that grows flowers, not thunder.", author = "Rumi", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "He who has a why to live can bear almost any how.", author = "Friedrich Nietzsche", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "That which does not kill us makes us stronger.", author = "Friedrich Nietzsche", category = CATEGORY_EXISTENTIAL),
        QuoteEntity(text = "To live is to suffer, to survive is to find some meaning in the suffering.", author = "Friedrich Nietzsche", category = CATEGORY_EXISTENTIAL),
    )
}
