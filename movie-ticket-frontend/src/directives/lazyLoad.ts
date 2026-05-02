import type { Directive, DirectiveBinding } from 'vue'

const lazyLoadObserver = new IntersectionObserver(
  entries => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const img = entry.target as HTMLImageElement
        const src = img.dataset.src

        if (src) {
          img.src = src
          img.classList.add('loaded')
          lazyLoadObserver.unobserve(img)
        }
      }
    })
  },
  {
    rootMargin: '50px 0px',
    threshold: 0.01
  }
)

const lazyLoad: Directive = {
  mounted(el: HTMLImageElement, binding: DirectiveBinding) {
    el.dataset.src = binding.value

    el.onerror = () => {
      el.src = '/placeholder.svg'
    }

    if ('loading' in HTMLImageElement.prototype) {
      el.src = binding.value
      el.loading = 'lazy'
    } else {
      el.classList.add('lazy')
      lazyLoadObserver.observe(el)
    }
  },

  updated(el: HTMLImageElement, binding: DirectiveBinding) {
    if (el.src !== binding.value) {
      el.dataset.src = binding.value
      if (!el.classList.contains('loaded')) {
        el.src = ''
        el.classList.add('lazy')
        lazyLoadObserver.observe(el)
      }
    }
  },

  unmounted(el: HTMLImageElement) {
    lazyLoadObserver.unobserve(el)
  }
}

export default lazyLoad
